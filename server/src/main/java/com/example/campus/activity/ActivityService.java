package com.example.campus.activity;

import com.example.campus.api.ApiDtos.*;
import com.example.campus.club.ClubEntity;
import com.example.campus.club.ClubRepository;
import com.example.campus.common.BusinessException;
import com.example.campus.user.UserEntity;
import com.example.campus.user.UserEntity.Role;
import com.example.campus.user.UserRepository;
import com.example.campus.venue.VenueEntity;
import com.example.campus.venue.VenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final FeedbackRepository feedbackRepository;
    private final ClubRepository clubRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;

    public ActivityService(ActivityRepository activityRepository, RegistrationRepository registrationRepository,
                           FeedbackRepository feedbackRepository, ClubRepository clubRepository,
                           VenueRepository venueRepository, UserRepository userRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
        this.feedbackRepository = feedbackRepository;
        this.clubRepository = clubRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ActivityEntity create(UserEntity user, CreateActivityRequest request) {
        requireRole(user, Role.ORGANIZER);
        ClubEntity club = clubRepository.findById(request.clubId())
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "社团不存在"));
        if (!Objects.equals(club.getOwner().getId(), user.getId())) {
            throw error(HttpStatus.FORBIDDEN, "只能管理自己负责的社团");
        }
        if (!"APPROVED".equals(club.getStatus()) || !List.of("QUALIFIED", "EXCELLENT").contains(club.getGrade())) {
            throw error(HttpStatus.CONFLICT, "社团注册通过且年审合格后才能申报活动");
        }
        VenueEntity venue = venueRepository.findById(request.venueId())
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "场地不存在"));
        validatePlan(request, venue);
        ActivityEntity activity = new ActivityEntity(
            club, venue, user, request.title(), request.category(), request.description(), request.rules(),
            blankToNull(request.audienceGrade()), request.startAt(), request.endAt(), request.capacity(),
            request.safetyPlan() == null ? "" : request.safetyPlan(), request.externalGuests(), request.budgetTotal()
        );
        return activityRepository.save(activity);
    }

    @Transactional
    public void projectDecision(UserEntity user, Long id, DecisionRequest request) {
        requireRole(user, Role.COMMITTEE);
        ActivityEntity activity = findForUpdate(id);
        requireStatus(activity.getProjectStatus(), "PENDING", "该活动立项已经处理");
        activity.setProjectStatus(request.approved() ? "APPROVED" : "REJECTED");
        activity.setProjectNote(request.note());
    }

    @Transactional
    public void venueDecision(UserEntity user, Long id, DecisionRequest request) {
        requireRole(user, Role.VENUE);
        ActivityEntity activity = findForUpdate(id);
        requireStatus(activity.getProjectStatus(), "APPROVED", "团委通过立项后才能审批场地");
        requireStatus(activity.getVenueStatus(), "PENDING", "该场地预约已经处理");
        if (request.approved()) {
            List<ActivityEntity> conflicts = activityRepository.findOverlapping(
                activity.getVenue().getId(), activity.getId(), activity.getStartAt(), activity.getEndAt()
            );
            if (!conflicts.isEmpty()) {
                throw error(HttpStatus.CONFLICT, "该场地在当前时间段已有有效预约");
            }
        }
        activity.setVenueStatus(request.approved() ? "APPROVED" : "REJECTED");
        activity.setVenueNote(request.note());
    }

    @Transactional
    public void publish(UserEntity user, Long id) {
        ActivityEntity activity = findForUpdate(id);
        requireOwnerOrCommittee(user, activity);
        requireStatus(activity.getProjectStatus(), "APPROVED", "立项审核尚未通过");
        requireStatus(activity.getVenueStatus(), "APPROVED", "场地审核尚未通过");
        activity.setStatus("OPEN");
    }

    @Transactional
    public String register(UserEntity user, Long id) {
        requireRole(user, Role.STUDENT);
        ActivityEntity activity = findForUpdate(id);
        synchronizeStatus(activity);
        if (!"OPEN".equals(activity.getStatus())) {
            throw error(HttpStatus.CONFLICT, "活动当前不接受报名");
        }
        if (activity.getAudienceGrade() != null && !activity.getAudienceGrade().equals(user.getYear())) {
            throw error(HttpStatus.FORBIDDEN, "不满足活动报名年级要求");
        }
        RegistrationEntity existing = registrationRepository.findByActivityIdAndStudentId(id, user.getId()).orElse(null);
        if (existing != null && !"CANCELLED".equals(existing.getStatus())) {
            throw error(HttpStatus.CONFLICT, "你已经报名或在候补队列中");
        }
        long confirmed = registrationRepository.countConfirmed(id);
        String status = confirmed < activity.getCapacity() ? "REGISTERED" : "WAITING";
        if (existing != null) {
            existing.setStatus(status);
            existing.setRegisteredAt(LocalDateTime.now());
            return status;
        }
        registrationRepository.save(new RegistrationEntity(activity, user, status));
        return status;
    }

    @Transactional
    public void drop(UserEntity user, Long id) {
        requireRole(user, Role.STUDENT);
        ActivityEntity activity = findForUpdate(id);
        synchronizeStatus(activity);
        RegistrationEntity registration = registrationRepository.findByActivityIdAndStudentId(id, user.getId())
            .orElseThrow(() -> error(HttpStatus.CONFLICT, "没有可取消的报名"));
        if (!List.of("REGISTERED", "WAITING").contains(registration.getStatus())) {
            throw error(HttpStatus.CONFLICT, "当前报名状态无法取消");
        }
        registration.setStatus("CANCELLED");
        promoteFirstWaiting(activity);
    }

    @Transactional
    public String openCheckin(UserEntity user, Long id) {
        ActivityEntity activity = findForUpdate(id);
        requireOwnerOrCommittee(user, activity);
        synchronizeStatus(activity);
        if (!"RUNNING".equals(activity.getStatus())) {
            throw error(HttpStatus.CONFLICT, "只有活动进行时才能开放签到");
        }
        if (activity.getCheckinCode() == null) {
            activity.setCheckinCode(String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000)));
        }
        return activity.getCheckinCode();
    }

    @Transactional
    public void checkin(UserEntity user, Long id, CheckinRequest request) {
        requireRole(user, Role.STUDENT);
        ActivityEntity activity = findForUpdate(id);
        synchronizeStatus(activity);
        if (!"RUNNING".equals(activity.getStatus()) || !request.code().equals(activity.getCheckinCode())) {
            throw error(HttpStatus.BAD_REQUEST, "签到码错误或签到尚未开放");
        }
        RegistrationEntity registration = registrationRepository.findByActivityIdAndStudentId(id, user.getId())
            .orElseThrow(() -> error(HttpStatus.CONFLICT, "只有已报名学生可以签到"));
        if (!"REGISTERED".equals(registration.getStatus())) {
            throw error(HttpStatus.CONFLICT, "当前报名状态无法签到");
        }
        registration.setStatus("CHECKED_IN");
        registration.setCheckedInAt(LocalDateTime.now());
    }

    @Transactional
    public void feedback(UserEntity user, Long id, FeedbackRequest request) {
        requireRole(user, Role.STUDENT);
        ActivityEntity activity = findForUpdate(id);
        synchronizeStatus(activity);
        if (!"ENDED".equals(activity.getStatus())) {
            throw error(HttpStatus.CONFLICT, "活动结束后才能提交反馈");
        }
        RegistrationEntity registration = registrationRepository.findByActivityIdAndStudentId(id, user.getId())
            .orElseThrow(() -> error(HttpStatus.FORBIDDEN, "只有已签到学生可以反馈"));
        if (!"CHECKED_IN".equals(registration.getStatus())) {
            throw error(HttpStatus.FORBIDDEN, "只有已签到学生可以反馈");
        }
        if (feedbackRepository.existsByActivityIdAndStudentId(id, user.getId())) {
            throw error(HttpStatus.CONFLICT, "你已经提交过反馈");
        }
        feedbackRepository.save(new FeedbackEntity(activity, user, request.rating(), request.comment()));
    }

    @Transactional(readOnly = true)
    public AskResponse ask(Long id, AskRequest request) {
        ActivityEntity activity = activityRepository.findById(id)
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "活动不存在"));
        long confirmed = registrationRepository.countConfirmed(id);
        String question = request.question();
        StringBuilder answer = new StringBuilder();
        if (question.matches(".*(时间|几点|何时|哪天|什么时候).*")) {
            answer.append("活动时间为 ").append(activity.getStartAt()).append(" 至 ").append(activity.getEndAt()).append("。\n");
        }
        if (question.matches(".*(地点|在哪|哪里|地址|场地).*")) {
            answer.append("活动地点为 ").append(activity.getVenue().getName()).append("（")
                .append(activity.getVenue().getAddress()).append("）。\n");
        }
        if (question.matches(".*(名额|还有|人数|容量|候补).*")) {
            answer.append("活动限额 ").append(activity.getCapacity()).append(" 人，当前剩余 ")
                .append(Math.max(0, activity.getCapacity() - confirmed)).append(" 个名额。\n");
        }
        if (question.matches(".*(要求|条件|材料|资格|谁可).*")) {
            answer.append("报名对象为 ").append(activity.getAudienceGrade() == null ? "所有年级" : activity.getAudienceGrade())
                .append("。").append(activity.getRules()).append("\n");
        }
        if (answer.isEmpty()) {
            answer.append("活动详情中没有足够信息，请联系社团负责人。");
        }
        return new AskResponse(answer.toString().trim(), "当前活动详情与报名记录");
    }

    private ActivityEntity findForUpdate(Long id) {
        return activityRepository.findByIdForUpdate(id)
            .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "活动不存在"));
    }

    private void validatePlan(CreateActivityRequest request, VenueEntity venue) {
        if (!request.endAt().isAfter(request.startAt())) {
            throw error(HttpStatus.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
        if (request.capacity() > venue.getCapacity()) {
            throw error(HttpStatus.BAD_REQUEST, "报名人数不能超过场地容量");
        }
        if (request.startAt().isBefore(LocalDateTime.now().plusDays(5))) {
            throw error(HttpStatus.BAD_REQUEST, "活动至少提前 5 天提交");
        }
        if ((venue.isOffCampus() || request.startAt().getHour() < 7 || request.endAt().getHour() >= 20)
            && (request.safetyPlan() == null || request.safetyPlan().isBlank())) {
            throw error(HttpStatus.BAD_REQUEST, "校外或非日间活动需要填写安全方案");
        }
    }

    private void synchronizeStatus(ActivityEntity activity) {
        LocalDateTime now = LocalDateTime.now();
        if ("CANCELLED".equals(activity.getStatus()) || "DRAFT".equals(activity.getStatus())) {
            return;
        }
        if (now.isBefore(activity.getStartAt())) {
            activity.setStatus("OPEN");
        } else if (now.isBefore(activity.getEndAt())) {
            activity.setStatus("RUNNING");
        } else {
            activity.setStatus("ENDED");
        }
    }

    private void promoteFirstWaiting(ActivityEntity activity) {
        if (registrationRepository.countConfirmed(activity.getId()) >= activity.getCapacity()) {
            return;
        }
        registrationRepository.findAllByActivityIdOrderByRegisteredAtAsc(activity.getId()).stream()
            .filter(item -> "WAITING".equals(item.getStatus()))
            .findFirst()
            .ifPresent(item -> item.setStatus("REGISTERED"));
    }

    private void requireOwnerOrCommittee(UserEntity user, ActivityEntity activity) {
        if (user.getRole() != Role.COMMITTEE
            && !(user.getRole() == Role.ORGANIZER && activity.getClub().getOwner().getId().equals(user.getId()))) {
            throw error(HttpStatus.FORBIDDEN, "只能管理本社团活动");
        }
    }

    private void requireRole(UserEntity user, Role role) {
        if (user.getRole() != role) {
            throw error(HttpStatus.FORBIDDEN, "当前账号没有该操作权限");
        }
    }

    private void requireStatus(String actual, String expected, String message) {
        if (!expected.equals(actual)) {
            throw error(HttpStatus.CONFLICT, message);
        }
    }

    private BusinessException error(HttpStatus status, String message) {
        return new BusinessException(status, message);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
