package com.swasthyapath.provider.dto;

import com.swasthyapath.common.domain.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProviderVerificationRequest(
    @NotNull(message = "Verification status is required")
    VerificationStatus status,

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    String verificationNotes
) {}
