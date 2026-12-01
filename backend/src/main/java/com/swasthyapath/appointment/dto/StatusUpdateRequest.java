package com.swasthyapath.appointment.dto;

import com.swasthyapath.appointment.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull(message = "New status is required")
        AppointmentStatus status,

        @Size(max = 500, message = "Reason must not exceed 500 characters")
        String reason
) {}
