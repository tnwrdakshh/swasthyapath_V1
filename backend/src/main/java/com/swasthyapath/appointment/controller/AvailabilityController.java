package com.swasthyapath.appointment.controller;

import com.swasthyapath.appointment.dto.*;
import com.swasthyapath.appointment.service.AvailabilityService;
import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.provider.entity.ProviderProfile;
import com.swasthyapath.provider.repository.ProviderProfileRepository;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/availability")
@Tag(name = "Availability", description = "Provider availability schedules and slots")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final ProviderProfileRepository providerProfileRepository;

    public AvailabilityController(
            AvailabilityService availabilityService,
            ProviderProfileRepository providerProfileRepository
    ) {
        this.availabilityService = availabilityService;
        this.providerProfileRepository = providerProfileRepository;
    }

    @PostMapping("/schedules")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add recurring weekly schedule for logged-in doctor")
    public ResponseEntity<ApiResponse<ProviderScheduleResponse>> createWeeklySchedule(
            @AuthenticationPrincipal UserPrincipal doctorPrincipal,
            @Valid @RequestBody ProviderScheduleRequest request
    ) {
        ProviderProfile profile = getDoctorProfile(doctorPrincipal.getId());
        ProviderScheduleResponse response = availabilityService.createWeeklySchedule(profile.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Weekly schedule created successfully", response));
    }

    @GetMapping("/schedules/providers/{providerId}")
    @Operation(summary = "Get weekly schedules for a provider")
    public ResponseEntity<ApiResponse<List<ProviderScheduleResponse>>> getWeeklySchedules(@PathVariable UUID providerId) {
        List<ProviderScheduleResponse> response = availabilityService.getWeeklySchedules(providerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/schedules/facilities/{facilityId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Get weekly schedules for a facility")
    public ResponseEntity<ApiResponse<List<ProviderScheduleResponse>>> getFacilitySchedules(@PathVariable UUID facilityId) {
        return ResponseEntity.ok(ApiResponse.success(availabilityService.getFacilitySchedules(facilityId)));
    }

    @PostMapping("/schedules/facilities/{facilityId}/providers/{providerId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Create weekly schedule for a provider at a permitted facility")
    public ResponseEntity<ApiResponse<ProviderScheduleResponse>> createFacilitySchedule(
            @PathVariable UUID facilityId,
            @PathVariable UUID providerId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProviderScheduleRequest request
    ) {
        boolean isPlatformAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + RoleName.PLATFORM_ADMIN.name()));
        ProviderScheduleResponse response = availabilityService.createScheduleForFacility(
                facilityId, providerId, request, principal.getId(), isPlatformAdmin);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Facility schedule created successfully", response));
    }

    @PostMapping("/dates")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add specific date availability for logged-in doctor")
    public ResponseEntity<ApiResponse<ProviderDateAvailabilityResponse>> addDateAvailability(
            @AuthenticationPrincipal UserPrincipal doctorPrincipal,
            @Valid @RequestBody ProviderDateAvailabilityRequest request
    ) {
        ProviderProfile profile = getDoctorProfile(doctorPrincipal.getId());
        ProviderDateAvailabilityResponse response = availabilityService.addDateAvailability(profile.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Date availability created successfully", response));
    }

    @PostMapping("/blocked-dates")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Block a specific date / leave for logged-in doctor")
    public ResponseEntity<ApiResponse<ProviderBlockedDateResponse>> addBlockedDate(
            @AuthenticationPrincipal UserPrincipal doctorPrincipal,
            @Valid @RequestBody ProviderBlockedDateRequest request
    ) {
        ProviderProfile profile = getDoctorProfile(doctorPrincipal.getId());
        ProviderBlockedDateResponse response = availabilityService.addBlockedDate(profile.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Blocked date recorded successfully", response));
    }

    @GetMapping("/blocked-dates/providers/{providerId}")
    @Operation(summary = "Get blocked dates for a provider")
    public ResponseEntity<ApiResponse<List<ProviderBlockedDateResponse>>> getBlockedDates(@PathVariable UUID providerId) {
        List<ProviderBlockedDateResponse> response = availabilityService.getBlockedDates(providerId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/slots")
    @Operation(summary = "Get available appointment slots for provider, facility, and date")
    public ResponseEntity<ApiResponse<List<AppointmentSlotResponse>>> getAvailableSlots(
            @RequestParam UUID providerId,
            @RequestParam UUID facilityId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<AppointmentSlotResponse> slots = availabilityService.getOrGenerateAvailableSlots(providerId, facilityId, date);
        return ResponseEntity.ok(ApiResponse.success(slots));
    }

    private ProviderProfile getDoctorProfile(UUID userId) {
        return providerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ForbiddenException("No doctor profile exists for logged in user"));
    }
}
