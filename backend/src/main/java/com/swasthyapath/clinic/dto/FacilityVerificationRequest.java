package com.swasthyapath.clinic.dto;

import com.swasthyapath.common.domain.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FacilityVerificationRequest(
        @NotNull(message = "Verification status is required")
        VerificationStatus verificationStatus,

        @Size(max = 500, message = "Verification notes must not exceed 500 characters")
        String notes
) {}
