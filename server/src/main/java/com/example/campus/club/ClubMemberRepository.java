package com.example.campus.club;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClubMemberRepository extends JpaRepository<ClubMemberEntity, Long> {
    long countByClubId(Long clubId);
}
