package com.swasthyapath.identity.service;

import com.swasthyapath.common.audit.AuditService;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.identity.dto.UpdateAccountStatusRequest;
import com.swasthyapath.identity.dto.UpdateUserRolesRequest;
import com.swasthyapath.identity.dto.UserSummaryResponse;
import com.swasthyapath.identity.entity.AccountStatus;
import com.swasthyapath.identity.entity.Role;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.RefreshTokenRepository;
import com.swasthyapath.identity.repository.RoleRepository;
import com.swasthyapath.identity.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class UserAdminService {

    private static final Logger log = LoggerFactory.getLogger(UserAdminService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditService auditService;

    public UserAdminService(UserRepository userRepository,
                            RoleRepository roleRepository,
                            RefreshTokenRepository refreshTokenRepository,
                            AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserSummaryResponse.from(user);
    }

    @Transactional(readOnly = true)
    public Page<UserSummaryResponse> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserSummaryResponse::from);
    }

    @Transactional
    public UserSummaryResponse updateAccountStatus(UUID targetUserId, UpdateAccountStatusRequest request, UUID actorId) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", targetUserId));

        AccountStatus previousStatus = user.getAccountStatus();
        user.setAccountStatus(request.accountStatus());
        User updatedUser = userRepository.save(user);

        if (request.accountStatus() == AccountStatus.SUSPENDED || request.accountStatus() == AccountStatus.DEACTIVATED) {
            refreshTokenRepository.revokeAllByUserId(targetUserId);
        }

        auditService.recordEvent("ACCOUNT_STATUS_CHANGED", actorId.toString(), "PLATFORM_ADMIN",
                "USER", targetUserId.toString(),
                String.format("Status changed from %s to %s. Reason: %s", previousStatus, request.accountStatus(), request.reason()));

        log.info("Account status updated for userId={} from {} to {} by adminId={}",
                targetUserId, previousStatus, request.accountStatus(), actorId);

        return UserSummaryResponse.from(updatedUser);
    }

    @Transactional
    public UserSummaryResponse updateUserRoles(UUID targetUserId, UpdateUserRolesRequest request, UUID actorId) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", targetUserId));

        Set<Role> newRoles = new HashSet<>();
        for (RoleName roleName : request.roles()) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
            newRoles.add(role);
        }

        user.setRoles(newRoles);
        User updatedUser = userRepository.save(user);

        auditService.recordEvent("USER_ROLES_UPDATED", actorId.toString(), "PLATFORM_ADMIN",
                "USER", targetUserId.toString(),
                "Roles updated to: " + request.roles());

        log.info("Roles updated for userId={} to {} by adminId={}", targetUserId, request.roles(), actorId);

        return UserSummaryResponse.from(updatedUser);
    }
}
