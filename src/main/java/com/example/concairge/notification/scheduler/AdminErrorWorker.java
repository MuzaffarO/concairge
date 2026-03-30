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
public class AdminErrorWorker {

    private final NotificationRepository notificationRepository;
    private final NotificationThreadControlRepository threadControlRepository;
    private final NotificationProducer notificationProducer;

    @Scheduled(fixedDelay = 120000) // Run every 2 minutes (120000ms)
    public void processAdminErrorNotifications() {
        try {
            log.debug("AdminErrorWorker: Starting processing cycle");

            NotificationThreadControl control = threadControlRepository
                    .findByNotificationType(NotificationType.ADMIN_ERROR)
                    .orElse(null);

            if (control != null && (!control.getEnabled() || control.getMaintenanceMode())) {
                log.debug("AdminErrorWorker: Skipping - thread is disabled or in maintenance mode");
                return;
            }

            List<Notification> notifications = notificationRepository
                    .findByStatusAndScheduledAtBeforeAndType(
                            NotificationStatus.PENDING,
                            LocalDateTime.now(),
                            NotificationType.ADMIN_ERROR
                    );

            if (notifications.isEmpty()) {
                log.debug("AdminErrorWorker: No pending notifications found");
                return;
            }

            log.info("AdminErrorWorker: Processing {} notifications", notifications.size());

            for (Notification notification : notifications) {
                try {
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
            log.error("AdminErrorWorker: Error during processing cycle", e);
        }
    }
}
