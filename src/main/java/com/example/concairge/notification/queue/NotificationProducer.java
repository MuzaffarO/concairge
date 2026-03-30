package com.example.concairge.notification.queue;

import com.example.concairge.common.constants.Constants;
import com.example.concairge.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishNotificationEvent(Notification notification) {
        try {
            log.info("Publishing notification event to queue: {}, notificationId: {}",
                    Constants.QUEUE_NOTIFICATION_EMAIL, notification.getId());

            Map<String, Object> message = new HashMap<>();
            message.put("notificationId", notification.getId());
            message.put("userId", notification.getUserId());
            message.put("type", notification.getType().name());
            message.put("channel", notification.getChannel().name());
            message.put("payloadJson", notification.getPayloadJson());

            rabbitTemplate.convertAndSend(
                    Constants.EXCHANGE_NOTIFICATION,
                    "notification.email",
                    message
            );

            log.info("Successfully published notification event for notificationId: {}", notification.getId());
        } catch (Exception e) {
            log.error("Failed to publish notification event for notificationId: {}", notification.getId(), e);
            throw new RuntimeException("Failed to publish notification event", e);
        }
    }

    public void publishAdminNotification(String errorType, String errorMessage, Long entityId) {
        try {
            log.info("Publishing admin notification to queue: {}", Constants.QUEUE_NOTIFICATION_ADMIN);

            Map<String, Object> message = new HashMap<>();
            message.put("errorType", errorType);
            message.put("errorMessage", errorMessage);
            message.put("entityId", entityId);
            message.put("timestamp", System.currentTimeMillis());

            rabbitTemplate.convertAndSend(
                    Constants.EXCHANGE_NOTIFICATION,
                    "notification.admin",
                    message
            );

            log.info("Successfully published admin notification for errorType: {}", errorType);
        } catch (Exception e) {
            log.error("Failed to publish admin notification", e);
        }
    }
}
