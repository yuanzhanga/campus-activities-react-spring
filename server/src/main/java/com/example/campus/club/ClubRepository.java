package com.example.campus.club;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<ClubEntity, Long> {
    List<ClubEntity> findAllByOrderByIdAsc();
    List<ClubEntity> findAllByOwnerId(Long ownerId);
    Optional<ClubEntity> findBySystemOwnedTrue();
}
