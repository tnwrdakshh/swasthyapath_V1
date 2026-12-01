package com.swasthyapath.notification.dto;

import com.swasthyapath.notification.entity.DeliveryStatus;
import com.swasthyapath.notification.entity.Notification;
import com.swasthyapath.notification.entity.NotificationChannel;
import com.swasthyapath.notification.entity.NotificationType;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationType type,
        String title,
        String message,
        NotificationChannel channel,
        DeliveryStatus deliveryStatus,
        String referenceType,
        UUID referenceId,
        boolean read,
        Instant readAt,
        Instant createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getType(),
                n.getTitle(),
                n.getMessage(),
                n.getChannel(),
                n.getDeliveryStatus(),
                n.getReferenceType(),
                n.getReferenceId(),
                n.isRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }
}
