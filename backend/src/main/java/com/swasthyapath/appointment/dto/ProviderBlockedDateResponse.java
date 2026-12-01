package com.swasthyapath.appointment.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ProviderBlockedDateResponse(
        UUID id,
        UUID providerId,
        UUID facilityId,
        LocalDate blockedDate,
        String reason
) {}
