package com.swasthyapath.identity.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.identity.dto.UserSummaryResponse;
import com.swasthyapath.identity.service.AuthService;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Identity", description = "User profile and object-level access endpoints")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user details")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(authService.getCurrentUser(principal.getId())));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN') or #userId == principal.id")
    @Operation(summary = "Get user by ID", description = "Object-level protected: users may only retrieve their own record unless holding PLATFORM_ADMIN role.")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(authService.getCurrentUser(userId)));
    }
}
