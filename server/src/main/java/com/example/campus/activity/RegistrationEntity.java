package com.example.campus.activity;

import com.example.campus.user.UserEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "activity_registration",
       uniqueConstraints = @UniqueConstraint(name = "uk_activity_student", columnNames = {"activity_id", "student_id"}))
public class RegistrationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ActivityEntity activity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity student;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    private LocalDateTime checkedInAt;

    protected RegistrationEntity() {
    }

    public RegistrationEntity(ActivityEntity activity, UserEntity student, String status) {
        this.activity = activity;
        this.student = student;
        this.status = status;
    }

    public Long getId() { return id; }
    public ActivityEntity getActivity() { return activity; }
    public UserEntity getStudent() { return student; }
    public String getStatus() { return status; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setStatus(String status) { this.status = status; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
}
