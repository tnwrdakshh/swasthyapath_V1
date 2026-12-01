package com.swasthyapath.appointment.dto;

import com.swasthyapath.appointment.entity.AppointmentStatus;
import java.time.Instant;
import java.util.UUID;

public record StatusHistoryResponse(
        UUID id,
        AppointmentStatus fromStatus,
        AppointmentStatus toStatus,
        String reason,
        UUID changedByUserId,
        Instant createdAt
) {}
