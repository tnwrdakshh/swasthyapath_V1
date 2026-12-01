package com.swasthyapath.appointment.dto;

import com.swasthyapath.appointment.entity.AppointmentStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        String bookingReference,
        UUID patientId,
        String patientName,
        String patientEmail,
        String patientPhone,
        UUID providerId,
        String providerName,
        String providerTitle,
        UUID facilityId,
        String facilityName,
        String facilityAddress,
        UUID slotId,
        Instant scheduledStart,
        Instant scheduledEnd,
        AppointmentStatus status,
        String reasonForVisit,
        String cancellationReason,
        UUID cancelledByUserId,
        Instant cancelledAt,
        List<StatusHistoryResponse> statusHistory,
        Instant createdAt,
        Instant updatedAt
) {}
