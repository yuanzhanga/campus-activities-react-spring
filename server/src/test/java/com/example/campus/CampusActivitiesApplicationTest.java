package com.example.campus;

import com.example.campus.activity.ActivityRepository;
import com.example.campus.activity.ActivityEntity;
import com.example.campus.activity.ActivityService;
import com.example.campus.activity.RegistrationRepository;
import com.example.campus.user.UserEntity;
import com.example.campus.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CampusActivitiesApplicationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private ActivityService activityService;

    @Test
    void loadsDemoDataAndJpaRepositories() {
        assertThat(userRepository.findByUsernameAndEnabledTrue("student")).isPresent();
        assertThat(activityRepository.count()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void reusingCancelledRegistrationDoesNotCreateDuplicateRows() {
        UserEntity student = userRepository.findByUsernameAndEnabledTrue("student").orElseThrow();
        ActivityEntity activity = activityRepository.findAllByOrderByStartAtAsc().stream()
            .filter(item -> "OPEN".equals(item.getStatus()))
            .findFirst()
            .orElseThrow();

        activityService.register(student, activity.getId());
        activityService.drop(student, activity.getId());
        activityService.register(student, activity.getId());

        assertThat(registrationRepository.findAllByActivityIdOrderByRegisteredAtAsc(activity.getId()))
            .filteredOn(item -> item.getStudent().getId().equals(student.getId()))
            .hasSize(1)
            .first()
            .extracting(item -> item.getStatus())
            .isEqualTo("REGISTERED");
    }
}
