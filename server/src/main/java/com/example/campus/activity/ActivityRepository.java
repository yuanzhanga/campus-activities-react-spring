package com.example.campus.activity;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<ActivityEntity, Long> {
    List<ActivityEntity> findAllByOrderByStartAtAsc();
    List<ActivityEntity> findAllByClubOwnerIdOrderByStartAtAsc(Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ActivityEntity a where a.id = :id")
    Optional<ActivityEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("""
        select a from ActivityEntity a
        where a.venue.id = :venueId
          and a.id <> :activityId
          and a.status <> 'CANCELLED'
          and a.venueStatus = 'APPROVED'
          and a.startAt < :endAt
          and a.endAt > :startAt
        """)
    List<ActivityEntity> findOverlapping(@Param("venueId") Long venueId, @Param("activityId") Long activityId,
                                         @Param("startAt") LocalDateTime startAt, @Param("endAt") LocalDateTime endAt);
}
