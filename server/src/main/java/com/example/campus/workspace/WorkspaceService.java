package com.example.campus.workspace;

import com.example.campus.activity.*;
import com.example.campus.api.ApiDtos.*;
import com.example.campus.club.ClubEntity;
import com.example.campus.club.ClubMemberRepository;
import com.example.campus.club.ClubRepository;
import com.example.campus.common.BusinessException;
import com.example.campus.notification.NotificationRepository;
import com.example.campus.user.UserEntity;
import com.example.campus.user.UserEntity.Role;
import com.example.campus.user.UserRepository;
import com.example.campus.venue.VenueEntity;
import com.example.campus.venue.VenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkspaceService {
    private final ActivityRepository activityRepository;
    private final RegistrationRepository registrationRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public WorkspaceService(ActivityRepository activityRepository, RegistrationRepository registrationRepository,
                            ClubRepository clubRepository, ClubMemberRepository clubMemberRepository,
                            VenueRepository venueRepository, UserRepository userRepository,
                            NotificationRepository notificationRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
        this.clubRepository = clubRepository;
        this.clubMemberRepository = clubMemberRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public WorkspaceResponse get(UserEntity user) {
        List<ActivityEntity> activities = visibleActivities(user);
        List<ActivityResponse> activityResponses = activities.stream()
            .map(activity -> toActivity(activity, user))
            .toList();
        List<ActivityResponse> recommendations = user.getRole() == Role.STUDENT
            ? activityResponses.stream()
                .filter(activity -> "OPEN".equals(activity.status()) && activity.myStatus() == null)
                .limit(5)
                .toList()
            : List.of();
        int published = (int) activityResponses.stream().filter(item -> !"DRAFT".equals(item.status())).count();
        int open = (int) activityResponses.stream().filter(item -> "OPEN".equals(item.status())).count();
        int pending = (int) activityResponses.stream().filter(item ->
            (user.getRole() == Role.COMMITTEE && "PENDING".equals(item.projectStatus()))
                || (user.getRole() == Role.VENUE && "APPROVED".equals(item.projectStatus()) && "PENDING".equals(item.venueStatus()))
        ).count();
        long registered = activityResponses.stream().mapToLong(ActivityResponse::registered).sum();
        StatsResponse stats = new StatsResponse(published, open, pending, registered);

        List<ClubResponse> clubs = clubRepository.findAllByOrderByIdAsc().stream()
            .filter(club -> !club.isSystemOwned() || user.getRole() == Role.COMMITTEE)
            .filter(club -> user.getRole() != Role.ORGANIZER || club.getOwner().getId().equals(user.getId()))
            .map(club -> new ClubResponse(
                club.getId(), club.getName(), club.getCategory(), club.getAdviser(), club.getOwner().getName(),
                club.getStatus(), club.getGrade(), clubMemberRepository.countByClubId(club.getId())
            ))
            .toList();
        List<VenueResponse> venues = venueRepository.findAllByOrderByIdAsc().stream().map(this::toVenue).toList();
        List<NotificationResponse> notifications = notificationRepository
            .findTop100ByUserIdOrderByIdDesc(user.getId()).stream()
            .map(item -> new NotificationResponse(item.getId(), item.getActivityId(), item.getMessage(),
                item.getCreatedAt(), item.getReadAt()))
            .toList();
        long unread = notificationRepository.countByUserIdAndReadAtIsNull(user.getId());
        return new WorkspaceResponse(UserResponse.from(user), stats, activityResponses, clubs, venues,
            recommendations, notifications, unread);
    }

    /**
     * 草稿只对申报人、所属社团负责人和当前待办审批人可见，避免未发布内容提前流出。
     */
    private List<ActivityEntity> visibleActivities(UserEntity user) {
        return activityRepository.findAllByOrderByStartAtAsc().stream()
            .filter(activity -> !"DRAFT".equals(activity.getStatus()) || canReviewDraft(activity, user))
            .toList();
    }

    private boolean canReviewDraft(ActivityEntity activity, UserEntity user) {
        if (activity.getSubmittedBy() != null && activity.getSubmittedBy().getId().equals(user.getId())) {
            return true;
        }
        if (user.getRole() == Role.ORGANIZER && activity.getClub() != null
            && activity.getClub().getOwner().getId().equals(user.getId())) {
            return true;
        }
        if (user.getRole() == Role.COMMITTEE && "PENDING".equals(activity.getProjectStatus())) {
            return true;
        }
        return user.getRole() == Role.VENUE
            && "APPROVED".equals(activity.getProjectStatus())
            && "PENDING".equals(activity.getVenueStatus());
    }

    private ActivityResponse toActivity(ActivityEntity activity, UserEntity user) {
        synchronizeStatus(activity);
        long registered = registrationRepository.countConfirmed(activity.getId());
        long waiting = registrationRepository.countWaiting(activity.getId());
        long checkedIn = registrationRepository.findAllByActivityIdOrderByRegisteredAtAsc(activity.getId()).stream()
            .filter(item -> "CHECKED_IN".equals(item.getStatus())).count();
        String mine = registrationRepository.findByActivityIdAndStudentId(activity.getId(), user.getId())
            .map(RegistrationEntity::getStatus).orElse(null);
        return new ActivityResponse(
            activity.getId(), activity.getClub().getId(), activity.getClub().getName(), activity.getTitle(),
            activity.getCategory(), activity.getDescription(), activity.getRules(), activity.getVenue().getId(),
            activity.getVenue().getName(), activity.getVenue().getAddress(), activity.getStartAt(), activity.getEndAt(),
            activity.getCapacity(), registered, waiting, checkedIn, activity.getProjectStatus(), activity.getVenueStatus(),
            activity.getStatus(), mine, activity.getCheckinCode() != null, user.getRole() == Role.ORGANIZER || user.getRole() == Role.COMMITTEE
                ? activity.getCheckinCode() : null, activity.getAudienceGrade(), activity.getSafetyPlan(), activity.getBudgetTotal()
        );
    }

    private VenueResponse toVenue(VenueEntity venue) {
        return new VenueResponse(venue.getId(), venue.getName(), venue.getAddress(), venue.getCapacity(),
            venue.getOpenMinute(), venue.getCloseMinute(), venue.isOffCampus());
    }

    private void synchronizeStatus(ActivityEntity activity) {
        if ("DRAFT".equals(activity.getStatus()) || "CANCELLED".equals(activity.getStatus())) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartAt())) {
            activity.setStatus("OPEN");
        } else if (now.isBefore(activity.getEndAt())) {
            activity.setStatus("RUNNING");
        } else {
            activity.setStatus("ENDED");
        }
    }
}
