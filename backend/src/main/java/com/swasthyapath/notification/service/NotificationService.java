package com.swasthyapath.notification.service;

import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.notification.channel.ExternalNotificationChannel;
import com.swasthyapath.notification.dto.NotificationResponse;
import com.swasthyapath.notification.entity.DeliveryStatus;
import com.swasthyapath.notification.entity.Notification;
import com.swasthyapath.notification.entity.NotificationChannel;
import com.swasthyapath.notification.entity.NotificationType;
import com.swasthyapath.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final List<ExternalNotificationChannel> externalChannels;

    public NotificationService(
            NotificationRepository notificationRepository,
            List<ExternalNotificationChannel> externalChannels
    ) {
        this.notificationRepository = notificationRepository;
        this.externalChannels = externalChannels;
    }

    /**
     * Records an in-application notification. Never throws to callers if persistence fails
     * during secondary appointment workflows.
     */
    public NotificationResponse createInAppNotification(
            UUID recipientUserId,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            UUID referenceId
    ) {
        Notification notification = new Notification();
        notification.setRecipientUserId(recipientUserId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setChannel(NotificationChannel.IN_APP);
        notification.setDeliveryStatus(DeliveryStatus.RECORDED);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);

        Notification saved = notificationRepository.save(notification);
        return NotificationResponse.from(saved);
    }

    public void recordSafely(
            UUID recipientUserId,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            UUID referenceId
    ) {
        try {
            createInAppNotification(recipientUserId, type, title, message, referenceType, referenceId);
        } catch (Exception ex) {
            log.warn("Failed to record notification for userId={} type={}: {}", recipientUserId, type, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(UUID userId, Pageable pageable) {
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::from);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByRecipientUserIdAndReadFalse(userId);
    }

    public NotificationResponse markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getRecipientUserId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to access this notification");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notification = notificationRepository.save(notification);
        }

        return NotificationResponse.from(notification);
    }

    public List<ExternalNotificationChannel> getExternalChannels() {
        return externalChannels;
    }
}
