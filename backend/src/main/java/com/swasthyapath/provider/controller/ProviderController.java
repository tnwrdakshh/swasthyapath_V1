package com.swasthyapath.provider.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.provider.dto.ProviderProfileRequest;
import com.swasthyapath.provider.dto.ProviderProfileResponse;
import com.swasthyapath.provider.dto.ProviderVerificationRequest;
import com.swasthyapath.provider.service.ProviderService;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/providers")
@Tag(name = "Providers", description = "Healthcare provider profile and verification endpoints")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Create logged-in doctor provider profile")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> createMyProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody ProviderProfileRequest request
    ) {
        ProviderProfileResponse response = providerService.createProfile(userPrincipal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Provider profile created successfully", response));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update logged-in doctor provider profile")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody ProviderProfileRequest request
    ) {
        ProviderProfileResponse response = providerService.updateProfile(userPrincipal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Provider profile updated successfully", response));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get logged-in doctor provider profile")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        ProviderProfileResponse response = providerService.getProfileByUserId(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get provider profile by ID")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> getProviderById(@PathVariable UUID id) {
        ProviderProfileResponse response = providerService.getProfileById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}/verification")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Admin verification of provider profile")
    public ResponseEntity<ApiResponse<ProviderProfileResponse>> updateVerificationStatus(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal adminPrincipal,
            @Valid @RequestBody ProviderVerificationRequest request
    ) {
        ProviderProfileResponse response = providerService.updateVerificationStatus(id, request, adminPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success("Provider verification status updated", response));
    }
}
