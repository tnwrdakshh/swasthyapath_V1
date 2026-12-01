package com.swasthyapath.clinic.dto;

import com.swasthyapath.common.domain.VerificationStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record FacilityProviderResponse(
        UUID associationId,
        UUID providerId,
        String professionalName,
        String professionalTitle,
        VerificationStatus verificationStatus,
        String relationshipType,
        BigDecimal consultationFee,
        String currency,
        boolean active
) {}
