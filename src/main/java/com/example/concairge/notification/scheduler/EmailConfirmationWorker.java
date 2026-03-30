package com.example.concairge.notification.scheduler;

import com.example.concairge.common.constants.NotificationStatus;
import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.notification.entity.Notification;
import com.example.concairge.notification.entity.NotificationThreadControl;
import com.example.concairge.notification.repository.NotificationRepository;
import com.example.concairge.notification.repository.NotificationThreadControlRepository;
import com.example.concairge.notification.queue.NotificationProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailConfirmationWorker {

    private final NotificationRepository notificationRepository;
    private final NotificationThreadControlRepository threadControlRepository;
    private final NotificationProducer notificationProducer;

    @Scheduled(fixedDelay = 60000) // Run every 60 seconds
    public void processEmailConfirmationNotifications() {
        try {
            log.debug("EmailConfirmationWorker: Starting processing cycle");

            // Check thread control
            NotificationThreadControl control = threadControlRepository
                    .findByNotificationType(NotificationType.EMAIL_CONFIRMATION)
                    .orElse(null);

            if (control != null && (!control.getEnabled() || control.getMaintenanceMode())) {
                log.debug("EmailConfirmationWorker: Skipping - thread is disabled or in maintenance mode");
                return;
            }

            // Fetch pending notifications
            List<Notification> notifications = notificationRepository
                    .findByStatusAndScheduledAtBeforeAndType(
                            NotificationStatus.PENDING,
                            LocalDateTime.now(),
                            NotificationType.EMAIL_CONFIRMATION
                    );

            if (notifications.isEmpty()) {
                log.debug("EmailConfirmationWorker: No pending notifications found");
                return;
            }

            log.info("EmailConfirmationWorker: Processing {} notifications", notifications.size());

            for (Notification notification : notifications) {
                try {
                    // Check retry limit
                    if (notification.getRetryCount() >= 3) {
                        log.warn("Max retries reached for notification: {}", notification.getId());
                        continue;
                    }

                    notificationProducer.publishNotificationEvent(notification);
                    log.info("Published notification: {} to queue", notification.getId());

                } catch (Exception e) {
                    log.error("Failed to publish notification: {}", notification.getId(), e);
                }
            }

        } catch (Exception e) {
            log.error("EmailConfirmationWorker: Error during processing cycle", e);
        }
    }
}
