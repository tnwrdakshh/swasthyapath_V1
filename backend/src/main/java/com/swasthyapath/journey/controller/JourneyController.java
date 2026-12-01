package com.swasthyapath.journey.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.journey.dto.JourneyInfoResponse;
import com.swasthyapath.journey.service.JourneyService;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journey")
@Tag(name = "Journey", description = "Logistical facility location, address, and external navigation links")
public class JourneyController {

    private final JourneyService journeyService;

    public JourneyController(JourneyService journeyService) {
        this.journeyService = journeyService;
    }

    @GetMapping("/facilities/{facilityId}")
    @Operation(summary = "Get facility location and external navigation links")
    public ResponseEntity<ApiResponse<JourneyInfoResponse>> getFacilityJourneyInfo(@PathVariable UUID facilityId) {
        return ResponseEntity.ok(ApiResponse.success(journeyService.getFacilityJourneyInfo(facilityId)));
    }

    @GetMapping("/appointments/{appointmentId}")
    @Operation(summary = "Get appointment-specific journey and facility navigation information")
    public ResponseEntity<ApiResponse<JourneyInfoResponse>> getAppointmentJourneyInfo(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                journeyService.getAppointmentJourneyInfo(appointmentId, principal)));
    }
}
