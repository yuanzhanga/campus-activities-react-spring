package com.example.campus.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<RegistrationEntity, Long> {
    Optional<RegistrationEntity> findByActivityIdAndStudentId(Long activityId, Long studentId);
    List<RegistrationEntity> findAllByActivityIdOrderByRegisteredAtAsc(Long activityId);

    @Query("select count(r) from RegistrationEntity r where r.activity.id = :activityId and r.status in ('REGISTERED','CHECKED_IN')")
    long countConfirmed(@Param("activityId") Long activityId);

    @Query("select count(r) from RegistrationEntity r where r.activity.id = :activityId and r.status = 'WAITING'")
    long countWaiting(@Param("activityId") Long activityId);
}
