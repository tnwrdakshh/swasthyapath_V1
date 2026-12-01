package com.swasthyapath.notification.channel;

import com.swasthyapath.notification.entity.DeliveryStatus;
import com.swasthyapath.notification.entity.Notification;
import com.swasthyapath.notification.entity.NotificationChannel;

/**
 * Abstraction for external notification dispatchers (Email, SMS).
 * Implementations must never claim delivery unless an external provider confirms acceptance.
 */
public interface ExternalNotificationChannel {

    NotificationChannel getChannel();

    DeliveryStatus dispatch(Notification notification);
}
