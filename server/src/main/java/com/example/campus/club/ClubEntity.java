package com.example.campus.club;

import com.example.campus.user.UserEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "club")
public class ClubEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(nullable = false, length = 50)
    private String adviser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity owner;

    @Column(nullable = false, length = 20)
    private String status = "APPROVED";

    @Column(nullable = false, length = 20)
    private String grade = "QUALIFIED";

    @Column(nullable = false, length = 500)
    private String charter;

    @Column(nullable = false)
    private boolean systemOwned = false;

    protected ClubEntity() {
    }

    public ClubEntity(String name, String category, String adviser, UserEntity owner, String charter) {
        this.name = name;
        this.category = category;
        this.adviser = adviser;
        this.owner = owner;
        this.charter = charter;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getAdviser() { return adviser; }
    public UserEntity getOwner() { return owner; }
    public String getStatus() { return status; }
    public String getGrade() { return grade; }
    public String getCharter() { return charter; }
    public boolean isSystemOwned() { return systemOwned; }
    public void setSystemOwned(boolean systemOwned) { this.systemOwned = systemOwned; }
    public void setStatus(String status) { this.status = status; }
    public void setGrade(String grade) { this.grade = grade; }
}
