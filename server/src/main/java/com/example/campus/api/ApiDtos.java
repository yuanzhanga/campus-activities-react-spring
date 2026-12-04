package com.example.campus.api;

import com.example.campus.user.UserEntity;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank @Size(max = 128) String password) {
    }

    public record DecisionRequest(boolean approved, @Size(max = 500) String note) {
    }

    public record CreateActivityRequest(
        Long clubId,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 30) String category,
        @NotBlank @Size(max = 3000) String description,
        @NotBlank @Size(max = 500) String rules,
        @NotNull Long venueId,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt,
        @NotNull @Min(1) Integer capacity,
        @Size(max = 20) String audienceGrade,
        @Size(max = 2000) String safetyPlan,
        boolean externalGuests,
        @NotNull @DecimalMin("0.00") BigDecimal budgetTotal
    ) {
    }

    public record CheckinRequest(@NotBlank @Pattern(regexp = "\\d{6}") String code) {
    }

    public record FeedbackRequest(@NotNull @Min(1) @Max(5) Integer rating, @Size(max = 500) String comment) {
    }

    public record AskRequest(@NotBlank @Size(max = 240) String question) {
    }

    public record UserResponse(Long id, String username, String name, UserEntity.Role role, String year, String major) {
        public static UserResponse from(UserEntity user) {
            return new UserResponse(user.getId(), user.getUsername(), user.getName(), user.getRole(), user.getYear(), user.getMajor());
        }
    }

    public record ActivityResponse(
        Long id,
        Long clubId,
        String clubName,
        String title,
        String category,
        String description,
        String rules,
        Long venueId,
        String venueName,
        String venueAddress,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Integer capacity,
        long registered,
        long waitlisted,
        long checkedIn,
        String projectStatus,
        String venueStatus,
        String status,
        String myStatus,
        boolean checkinOpen,
        String checkinCode,
        String audienceGrade,
        String safetyPlan,
        BigDecimal budgetTotal
    ) {
    }

    public record ClubResponse(
        Long id,
        String name,
        String category,
        String adviser,
        String ownerName,
        String status,
        String grade,
        long memberCount
    ) {
    }

    public record VenueResponse(
        Long id,
        String name,
        String address,
        Integer capacity,
        Integer openMinute,
        Integer closeMinute,
        boolean offCampus
    ) {
    }

    public record StatsResponse(int publishedActivities, int openActivities, int pendingActivities, long registeredCount) {
    }

    public record NotificationResponse(
        Long id,
        Long activityId,
        String message,
        LocalDateTime createdAt,
        LocalDateTime readAt
    ) {
    }

    public record WorkspaceResponse(
        UserResponse user,
        StatsResponse stats,
        List<ActivityResponse> activities,
        List<ClubResponse> clubs,
        List<VenueResponse> venues,
        List<ActivityResponse> recommendations,
        List<NotificationResponse> notifications,
        long unreadCount
    ) {
    }

    public record AskResponse(String answer, String source) {
    }
}
