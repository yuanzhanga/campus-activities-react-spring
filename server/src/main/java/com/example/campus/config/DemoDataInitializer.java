package com.example.campus.config;

import com.example.campus.activity.*;
import com.example.campus.club.*;
import com.example.campus.user.UserEntity;
import com.example.campus.user.UserEntity.Role;
import com.example.campus.user.UserRepository;
import com.example.campus.venue.VenueEntity;
import com.example.campus.venue.VenueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DemoDataInitializer {

    @Bean
    CommandLineRunner initializeDemoData(UserRepository userRepository, ClubRepository clubRepository,
                                         ClubMemberRepository memberRepository, VenueRepository venueRepository,
                                         ActivityRepository activityRepository, RegistrationRepository registrationRepository,
                                         PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                ensureCommitteeClub(userRepository, clubRepository);
                return;
            }
            String password = passwordEncoder.encode("CampusDemo26!");
            UserEntity committee = userRepository.save(new UserEntity("committee", password, "林老师", Role.COMMITTEE, null, null));
            UserEntity clubOwner = userRepository.save(new UserEntity("club", password, "陈宇", Role.ORGANIZER, null, null));
            UserEntity student = userRepository.save(new UserEntity("student", password, "李可", Role.STUDENT, "大二", "计算机科学"));
            UserEntity student2 = userRepository.save(new UserEntity("student2", password, "王晨", Role.STUDENT, "大二", "计算机科学"));
            UserEntity venueAdmin = userRepository.save(new UserEntity("venue", password, "周老师", Role.VENUE, null, null));
            userRepository.save(new UserEntity("leader", password, "张主任", Role.LEADER, null, null));

            ClubEntity techClub = clubRepository.save(new ClubEntity(
                "开源技术社", "学术科技", "王老师", clubOwner, "面向全校学生开展技术交流和实践活动。"
            ));
            memberRepository.save(new ClubMemberEntity(techClub, student, "成员"));
            memberRepository.save(new ClubMemberEntity(techClub, student2, "成员"));

            VenueEntity lab = venueRepository.save(new VenueEntity("创新实验室", "图书馆东侧二层", 36, 0, 1440, false));
            VenueEntity center = venueRepository.save(new VenueEntity("学生活动中心", "南区活动中心 101", 80, 480, 1320, false));
            venueRepository.save(new VenueEntity("社区志愿站", "西门外社区服务站", 24, 540, 1200, true));

            LocalDateTime now = LocalDateTime.now();
            ActivityEntity open = new ActivityEntity(
                techClub, lab, clubOwner, "从零提交第一个开源 PR", "学术科技",
                "用一场动手工作坊练习分支、提交和代码评审。请自带电脑。",
                "所有年级均可报名，活动开始前到场。", null, now.plusDays(7).withHour(14).withMinute(0).withSecond(0).withNano(0),
                now.plusDays(7).withHour(16).withMinute(0).withSecond(0).withNano(0), 24,
                "现场安排负责人和引导员。", false, new BigDecimal("120.00")
            );
            open.setProjectStatus("APPROVED");
            open.setVenueStatus("APPROVED");
            open.setStatus("OPEN");
            activityRepository.save(open);

            ActivityEntity running = new ActivityEntity(
                techClub, center, clubOwner, "技术分享午后场", "学术科技",
                "听三位同学分享开发工具和学习经验，设有交流环节。",
                "所有年级均可报名，活动开始前到场。", null, now.minusMinutes(20),
                now.plusMinutes(100), 16, "现场安排负责人和引导员。", false, new BigDecimal("120.00")
            );
            running.setProjectStatus("APPROVED");
            running.setVenueStatus("APPROVED");
            running.setStatus("RUNNING");
            running.setCheckinCode("246810");
            activityRepository.save(running);

            ActivityEntity ended = new ActivityEntity(
                techClub, center, clubOwner, "校园数字影像展", "文化艺术",
                "学生作品观展和交流。", "所有年级均可报名。", null,
                now.minusDays(5).withHour(14).withMinute(0), now.minusDays(5).withHour(16).withMinute(0),
                30, "现场安排负责人和引导员。", false, new BigDecimal("80.00")
            );
            ended.setProjectStatus("APPROVED");
            ended.setVenueStatus("APPROVED");
            ended.setStatus("ENDED");
            activityRepository.save(ended);

            registrationRepository.save(new RegistrationEntity(open, student2, "REGISTERED"));
            RegistrationEntity checked = new RegistrationEntity(running, student, "CHECKED_IN");
            checked.setCheckedInAt(now.minusMinutes(10));
            registrationRepository.save(checked);
            RegistrationEntity endedCheckin = new RegistrationEntity(ended, student, "CHECKED_IN");
            endedCheckin.setCheckedInAt(now.minusDays(5).withHour(14).withMinute(5));
            registrationRepository.save(endedCheckin);
            ensureCommitteeClub(userRepository, clubRepository);
        };
    }

    /**
     * 团委发布校级活动需要一个活动主体；单独建系统社团，避免活动主表的社团字段为空。
     * 已有数据库也要补建，因此不能放在首次初始化分支里。
     */
    private void ensureCommitteeClub(UserRepository userRepository, ClubRepository clubRepository) {
        if (clubRepository.findBySystemOwnedTrue().isPresent()) {
            return;
        }
        userRepository.findByUsernameAndEnabledTrue("committee").ifPresent(admin -> {
            ClubEntity club = new ClubEntity("校团委", "校级活动", "校团委", admin, "团委直属活动，由团委直接发布并协调场地。");
            club.setSystemOwned(true);
            club.setGrade("EXCELLENT");
            clubRepository.save(club);
        });
    }
}
