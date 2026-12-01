package com.swasthyapath.appointment.controller;

import com.swasthyapath.appointment.dto.AppointmentResponse;
import com.swasthyapath.appointment.dto.BookingRequest;
import com.swasthyapath.appointment.dto.CancellationRequest;
import com.swasthyapath.appointment.dto.RescheduleRequest;
import com.swasthyapath.appointment.dto.StatusUpdateRequest;
import com.swasthyapath.appointment.service.AppointmentService;
import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
@Tag(name = "Appointments", description = "Appointment booking, management, and lifecycle operations")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book an appointment for the authenticated patient")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal UserPrincipal patientPrincipal,
            @Valid @RequestBody BookingRequest request
    ) {
        AppointmentResponse response = appointmentService.bookAppointment(patientPrincipal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment booked successfully", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user appointment history")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "scheduledStart"));
        Page<AppointmentResponse> appointments = appointmentService.getMyAppointments(userPrincipal, pageable);
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }

    @GetMapping("/facility/{facilityId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Get appointments for a permitted healthcare facility")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getFacilityAppointments(
            @PathVariable UUID facilityId,
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "scheduledStart"));
        Page<AppointmentResponse> appointments = appointmentService.getFacilityAppointments(facilityId, userPrincipal, pageable);
        return ResponseEntity.ok(ApiResponse.success(appointments));
    }

    @GetMapping("/{appointmentId}")
    @Operation(summary = "Get appointment details by ID")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        AppointmentResponse response = appointmentService.getAppointmentById(appointmentId, userPrincipal);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{appointmentId}/cancel")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CancellationRequest request
    ) {
        AppointmentResponse response = appointmentService.cancelAppointment(appointmentId, request, userPrincipal);
        return ResponseEntity.ok(ApiResponse.success("Appointment cancelled successfully", response));
    }

    @PostMapping("/{appointmentId}/reschedule")
    @Operation(summary = "Reschedule an appointment to a new slot")
    public ResponseEntity<ApiResponse<AppointmentResponse>> rescheduleAppointment(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody RescheduleRequest request
    ) {
        AppointmentResponse response = appointmentService.rescheduleAppointment(appointmentId, request, userPrincipal);
        return ResponseEntity.ok(ApiResponse.success("Appointment rescheduled successfully", response));
    }

    @PatchMapping("/{appointmentId}/status")
    @PreAuthorize("hasAnyRole('DOCTOR', 'CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Update appointment status (e.g., COMPLETED, NO_SHOW, REJECTED)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateStatus(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        AppointmentResponse response = appointmentService.updateStatus(appointmentId, request, userPrincipal);
        return ResponseEntity.ok(ApiResponse.success("Appointment status updated successfully", response));
    }
}
