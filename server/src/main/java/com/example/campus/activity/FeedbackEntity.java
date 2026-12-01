package com.example.campus.activity;

import com.example.campus.user.UserEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "activity_feedback",
       uniqueConstraints = @UniqueConstraint(name = "uk_feedback_activity_student", columnNames = {"activity_id", "student_id"}))
public class FeedbackEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ActivityEntity activity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity student;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected FeedbackEntity() {
    }

    public FeedbackEntity(ActivityEntity activity, UserEntity student, Integer rating, String comment) {
        this.activity = activity;
        this.student = student;
        this.rating = rating;
        this.comment = comment;
    }

    public Integer getRating() { return rating; }
}
