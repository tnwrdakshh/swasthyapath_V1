package com.swasthyapath.identity.controller;

import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.identity.dto.UpdateAccountStatusRequest;
import com.swasthyapath.identity.dto.UpdateUserRolesRequest;
import com.swasthyapath.identity.dto.UserSummaryResponse;
import com.swasthyapath.identity.service.UserAdminService;
import com.swasthyapath.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
@Tag(name = "Identity", description = "Platform administrator user, role, and status management")
public class AdminUserController {

    private final UserAdminService userAdminService;

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    @Operation(summary = "List all users", description = "Paginated list of user accounts (PLATFORM_ADMIN only).")
    public ResponseEntity<ApiResponse<Page<UserSummaryResponse>>> listUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userAdminService.listUsers(pageable)));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user account by ID (Admin)")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(userAdminService.getUserById(userId)));
    }

    @PatchMapping("/{userId}/status")
    @Operation(summary = "Update user account status", description = "Changes account status (e.g. ACTIVE, SUSPENDED, DEACTIVATED) and revokes tokens if suspended/deactivated.")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> updateAccountStatus(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateAccountStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserSummaryResponse updated = userAdminService.updateAccountStatus(userId, request, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Account status updated", updated));
    }

    @PutMapping("/{userId}/roles")
    @Operation(summary = "Update user roles", description = "Assigns platform roles to a user account (PLATFORM_ADMIN only).")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> updateUserRoles(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRolesRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserSummaryResponse updated = userAdminService.updateUserRoles(userId, request, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("User roles updated", updated));
    }
}
