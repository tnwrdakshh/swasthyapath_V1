package com.swasthyapath.appointment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record RescheduleRequest(
        @NotNull(message = "New slot ID is required")
        UUID newSlotId,

        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason
) {}
