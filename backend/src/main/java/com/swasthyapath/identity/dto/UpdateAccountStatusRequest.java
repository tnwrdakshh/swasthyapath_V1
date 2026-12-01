package com.swasthyapath.identity.dto;

import com.swasthyapath.identity.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateAccountStatusRequest(
        @NotNull(message = "Account status is required")
        AccountStatus accountStatus,

        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason
) {}
