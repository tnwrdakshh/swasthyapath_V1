package com.swasthyapath.appointment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record BookingRequest(
        @NotNull(message = "Slot ID is required")
        UUID slotId,

        @Size(max = 500, message = "Reason for visit must not exceed 500 characters")
        String reasonForVisit
) {}
