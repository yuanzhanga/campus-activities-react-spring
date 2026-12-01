package com.example.campus.activity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<FeedbackEntity, Long> {
    boolean existsByActivityIdAndStudentId(Long activityId, Long studentId);
    List<FeedbackEntity> findAllByActivityId(Long activityId);
}
