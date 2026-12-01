package com.swasthyapath.notification.channel;

import com.swasthyapath.notification.entity.DeliveryStatus;
import com.swasthyapath.notification.entity.Notification;
import com.swasthyapath.notification.entity.NotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NoOpSmsNotificationChannel implements ExternalNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(NoOpSmsNotificationChannel.class);

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.SMS;
    }

    @Override
    public DeliveryStatus dispatch(Notification notification) {
        log.debug("SMS gateway not configured; external dispatch skipped for notification id={}", notification.getId());
        return DeliveryStatus.EXTERNAL_DISPATCH_SKIPPED;
    }
}
