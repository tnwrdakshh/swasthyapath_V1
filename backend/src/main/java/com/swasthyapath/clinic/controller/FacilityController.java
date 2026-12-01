package com.swasthyapath.clinic.controller;

import com.swasthyapath.clinic.dto.FacilityProviderAssociationRequest;
import com.swasthyapath.clinic.dto.FacilityProviderResponse;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.dto.FacilityVerificationRequest;
import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.clinic.service.FacilityService;
import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.common.domain.VerificationStatus;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/facilities")
@Tag(name = "Clinic", description = "Healthcare facility directory, profile management, and verification")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @GetMapping
    @Operation(summary = "List and filter healthcare facilities", description = "Publicly searchable directory of hospitals and clinics.")
    public ResponseEntity<ApiResponse<Page<FacilityResponse>>> listFacilities(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) FacilityType facilityType,
            @RequestParam(required = false) VerificationStatus verificationStatus,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                facilityService.searchFacilities(city, state, facilityType, verificationStatus, q, pageable)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "List facilities managed by the authenticated facility administrator")
    public ResponseEntity<ApiResponse<List<FacilityResponse>>> getMyFacilities(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                facilityService.getMyFacilities(principal.getId(), isPlatformAdmin(principal))));
    }

    @GetMapping("/{facilityId}")
    @Operation(summary = "Get healthcare facility by ID")
    public ResponseEntity<ApiResponse<FacilityResponse>> getFacilityById(@PathVariable UUID facilityId) {
        return ResponseEntity.ok(ApiResponse.success(facilityService.getFacilityById(facilityId)));
    }

    @GetMapping("/{facilityId}/providers")
    @Operation(summary = "List providers associated with a healthcare facility")
    public ResponseEntity<ApiResponse<List<FacilityProviderResponse>>> getFacilityProviders(@PathVariable UUID facilityId) {
        return ResponseEntity.ok(ApiResponse.success(facilityService.getFacilityProviders(facilityId)));
    }

    @PostMapping("/{facilityId}/providers")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Associate a provider with a permitted healthcare facility")
    public ResponseEntity<ApiResponse<FacilityProviderResponse>> associateProvider(
            @PathVariable UUID facilityId,
            @Valid @RequestBody FacilityProviderAssociationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        FacilityProviderResponse created = facilityService.associateProvider(
                facilityId, request, principal.getId(), isPlatformAdmin(principal));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Provider associated with facility successfully", created));
    }

    @DeleteMapping("/{facilityId}/providers/{providerId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Remove a provider association from a permitted healthcare facility")
    public ResponseEntity<ApiResponse<Void>> removeProviderAssociation(
            @PathVariable UUID facilityId,
            @PathVariable UUID providerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        facilityService.removeProviderAssociation(facilityId, providerId, principal.getId(), isPlatformAdmin(principal));
        return ResponseEntity.ok(ApiResponse.success("Provider association removed", null));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Register a new healthcare facility", description = "Creates a facility record with PENDING verification status.")
    public ResponseEntity<ApiResponse<FacilityResponse>> createFacility(
            @Valid @RequestBody FacilityRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        FacilityResponse created = facilityService.createFacility(request, principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Healthcare facility created successfully", created));
    }

    @PutMapping("/{facilityId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'HOSPITAL_ADMIN', 'PLATFORM_ADMIN')")
    @Operation(summary = "Update healthcare facility profile", description = "Facility admins may update their own facilities; PLATFORM_ADMIN may update any.")
    public ResponseEntity<ApiResponse<FacilityResponse>> updateFacility(
            @PathVariable UUID facilityId,
            @Valid @RequestBody FacilityRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isPlatformAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PLATFORM_ADMIN"));
        FacilityResponse updated = facilityService.updateFacility(facilityId, request, principal.getId(), isPlatformAdmin);
        return ResponseEntity.ok(ApiResponse.success("Healthcare facility updated successfully", updated));
    }

    @PatchMapping("/{facilityId}/verification")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Verify or update verification status of a facility", description = "Restricted to PLATFORM_ADMIN.")
    public ResponseEntity<ApiResponse<FacilityResponse>> verifyFacility(
            @PathVariable UUID facilityId,
            @Valid @RequestBody FacilityVerificationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        FacilityResponse updated = facilityService.verifyFacility(facilityId, request, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Facility verification status updated", updated));
    }

    private boolean isPlatformAdmin(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PLATFORM_ADMIN"));
    }
}
