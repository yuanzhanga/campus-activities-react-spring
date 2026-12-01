package com.example.campus.club;

import com.example.campus.user.UserEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "club_member",
       uniqueConstraints = @UniqueConstraint(name = "uk_club_member", columnNames = {"club_id", "user_id"}))
public class ClubMemberEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ClubEntity club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity user;

    @Column(nullable = false, length = 50)
    private String duty;

    protected ClubMemberEntity() {
    }

    public ClubMemberEntity(ClubEntity club, UserEntity user, String duty) {
        this.club = club;
        this.user = user;
        this.duty = duty;
    }
}
