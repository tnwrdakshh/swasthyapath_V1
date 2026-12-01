package com.swasthyapath.appointment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record ProviderBlockedDateRequest(
        @NotNull(message = "Blocked date is required")
        LocalDate blockedDate,

        UUID facilityId,

        @Size(max = 255, message = "Reason must not exceed 255 characters")
        String reason
) {}
