package com.example.campus.user;

import jakarta.persistence.*;

@Entity
@Table(name = "sys_user")
public class UserEntity {
    public enum Role { COMMITTEE, ORGANIZER, STUDENT, VENUE, LEADER }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "entry_year", length = 20)
    private String year;

    @Column(length = 100)
    private String major;

    @Column(nullable = false)
    private boolean enabled = true;

    protected UserEntity() {
    }

    public UserEntity(String username, String passwordHash, String name, Role role, String year, String major) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.role = role;
        this.year = year;
        this.major = major;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public String getYear() { return year; }
    public String getMajor() { return major; }
    public boolean isEnabled() { return enabled; }
}
