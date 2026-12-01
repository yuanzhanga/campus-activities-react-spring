package com.example.campus.venue;

import com.example.campus.api.ApiDtos.VenueResponse;
import com.example.campus.common.ApiResponse;
import com.example.campus.common.CurrentUser;
import com.example.campus.user.UserEntity;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {
    private final VenueRepository venueRepository;
    private final CurrentUser currentUser;

    public VenueController(VenueRepository venueRepository, CurrentUser currentUser) {
        this.venueRepository = venueRepository;
        this.currentUser = currentUser;
    }

    @GetMapping
    public ApiResponse<List<VenueResponse>> list(HttpSession session) {
        UserEntity ignored = currentUser.require(session);
        return ApiResponse.ok(venueRepository.findAllByOrderByIdAsc().stream()
            .map(venue -> new VenueResponse(venue.getId(), venue.getName(), venue.getAddress(), venue.getCapacity(),
                venue.getOpenMinute(), venue.getCloseMinute(), venue.isOffCampus()))
            .toList());
    }
}
