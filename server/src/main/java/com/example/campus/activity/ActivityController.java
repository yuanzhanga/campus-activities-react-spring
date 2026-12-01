package com.example.campus.activity;

import com.example.campus.api.ApiDtos.*;
import com.example.campus.common.ApiResponse;
import com.example.campus.common.CurrentUser;
import com.example.campus.user.UserEntity;
import com.example.campus.workspace.WorkspaceService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ActivityController {
    private final CurrentUser currentUser;
    private final ActivityService activityService;
    private final WorkspaceService workspaceService;

    public ActivityController(CurrentUser currentUser, ActivityService activityService, WorkspaceService workspaceService) {
        this.currentUser = currentUser;
        this.activityService = activityService;
        this.workspaceService = workspaceService;
    }

    @GetMapping("/workspace")
    public ApiResponse<WorkspaceResponse> workspace(HttpSession session) {
        return ApiResponse.ok(workspaceService.get(currentUser.require(session)));
    }

    @PostMapping("/activities")
    public ApiResponse<Void> create(@Valid @RequestBody CreateActivityRequest request, HttpSession session) {
        activityService.create(currentUser.require(session), request);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/project-approve")
    public ApiResponse<Void> projectApprove(@PathVariable Long id, @Valid @RequestBody DecisionRequest request, HttpSession session) {
        activityService.projectDecision(currentUser.require(session), id, request);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/venue-approve")
    public ApiResponse<Void> venueApprove(@PathVariable Long id, @Valid @RequestBody DecisionRequest request, HttpSession session) {
        activityService.venueDecision(currentUser.require(session), id, request);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/publish")
    public ApiResponse<Void> publish(@PathVariable Long id, HttpSession session) {
        activityService.publish(currentUser.require(session), id);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/registrations")
    public ApiResponse<RegistrationResult> register(@PathVariable Long id, HttpSession session) {
        String status = activityService.register(currentUser.require(session), id);
        return ApiResponse.ok(new RegistrationResult(status));
    }

    @DeleteMapping("/activities/{id}/registrations/me")
    public ApiResponse<Void> drop(@PathVariable Long id, HttpSession session) {
        activityService.drop(currentUser.require(session), id);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/checkin/open")
    public ApiResponse<CheckinResult> openCheckin(@PathVariable Long id, HttpSession session) {
        return ApiResponse.ok(new CheckinResult(activityService.openCheckin(currentUser.require(session), id)));
    }

    @PostMapping("/activities/{id}/checkin")
    public ApiResponse<Void> checkin(@PathVariable Long id, @Valid @RequestBody CheckinRequest request, HttpSession session) {
        activityService.checkin(currentUser.require(session), id, request);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/feedback")
    public ApiResponse<Void> feedback(@PathVariable Long id, @Valid @RequestBody FeedbackRequest request, HttpSession session) {
        activityService.feedback(currentUser.require(session), id, request);
        return ApiResponse.ok();
    }

    @PostMapping("/activities/{id}/questions")
    public ApiResponse<AskResponse> ask(@PathVariable Long id, @Valid @RequestBody AskRequest request, HttpSession session) {
        currentUser.require(session);
        return ApiResponse.ok(activityService.ask(id, request));
    }

    public record RegistrationResult(String status) {
    }

    public record CheckinResult(String code) {
    }
}
