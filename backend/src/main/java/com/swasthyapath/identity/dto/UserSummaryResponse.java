package com.swasthyapath.identity.dto;

import com.swasthyapath.identity.entity.AccountStatus;
import com.swasthyapath.identity.entity.Role;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.identity.entity.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserSummaryResponse(
        UUID id,
        String email,
        String phone,
        String fullName,
        AccountStatus accountStatus,
        Set<RoleName> roles,
        Instant createdAt
) {
    public static UserSummaryResponse from(User user) {
        Set<RoleName> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getFullName(),
                user.getAccountStatus(),
                roleNames,
                user.getCreatedAt()
        );
    }
}
