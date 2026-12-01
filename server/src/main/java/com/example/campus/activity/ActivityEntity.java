package com.example.campus.activity;

import com.example.campus.club.ClubEntity;
import com.example.campus.user.UserEntity;
import com.example.campus.venue.VenueEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity")
public class ActivityEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ClubEntity club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private VenueEntity venue;

    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity submittedBy;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 500)
    private String rules;

    @Column(length = 20)
    private String audienceGrade;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime endAt;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String safetyPlan;

    @Column(nullable = false)
    private boolean externalGuests;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal budgetTotal = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String projectStatus = "PENDING";

    @Column(nullable = false, length = 20)
    private String venueStatus = "PENDING";

    @Column(length = 500)
    private String projectNote;

    @Column(length = 500)
    private String venueNote;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(length = 10)
    private String checkinCode;

    @Column(length = 500)
    private String cancelReason;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ActivityEntity() {
    }

    public ActivityEntity(ClubEntity club, VenueEntity venue, UserEntity submittedBy, String title, String category,
                          String description, String rules, String audienceGrade, LocalDateTime startAt,
                          LocalDateTime endAt, Integer capacity, String safetyPlan, boolean externalGuests,
                          BigDecimal budgetTotal) {
        this.club = club;
        this.venue = venue;
        this.submittedBy = submittedBy;
        this.title = title;
        this.category = category;
        this.description = description;
        this.rules = rules;
        this.audienceGrade = audienceGrade;
        this.startAt = startAt;
        this.endAt = endAt;
        this.capacity = capacity;
        this.safetyPlan = safetyPlan;
        this.externalGuests = externalGuests;
        this.budgetTotal = budgetTotal;
    }

    public Long getId() { return id; }
    public ClubEntity getClub() { return club; }
    public VenueEntity getVenue() { return venue; }
    public UserEntity getSubmittedBy() { return submittedBy; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getRules() { return rules; }
    public String getAudienceGrade() { return audienceGrade; }
    public LocalDateTime getStartAt() { return startAt; }
    public LocalDateTime getEndAt() { return endAt; }
    public Integer getCapacity() { return capacity; }
    public String getSafetyPlan() { return safetyPlan; }
    public boolean isExternalGuests() { return externalGuests; }
    public BigDecimal getBudgetTotal() { return budgetTotal; }
    public String getProjectStatus() { return projectStatus; }
    public String getVenueStatus() { return venueStatus; }
    public String getProjectNote() { return projectNote; }
    public String getVenueNote() { return venueNote; }
    public String getStatus() { return status; }
    public String getCheckinCode() { return checkinCode; }
    public void setProjectStatus(String projectStatus) { this.projectStatus = projectStatus; }
    public void setVenueStatus(String venueStatus) { this.venueStatus = venueStatus; }
    public void setProjectNote(String projectNote) { this.projectNote = projectNote; }
    public void setVenueNote(String venueNote) { this.venueNote = venueNote; }
    public void setStatus(String status) { this.status = status; }
    public void setCheckinCode(String checkinCode) { this.checkinCode = checkinCode; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
}
