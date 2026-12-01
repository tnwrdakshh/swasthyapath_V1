package com.swasthyapath.identity.dto;

import com.swasthyapath.identity.entity.RoleName;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record UpdateUserRolesRequest(
        @NotEmpty(message = "At least one role must be specified")
        Set<RoleName> roles
) {}
