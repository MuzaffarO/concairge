package com.example.concairge.notification.queue;

import com.example.concairge.common.constants.Constants;
import com.example.concairge.notification.email.EmailSenderService;
import com.example.concairge.notification.dto.EmailPayload;
import com.example.concairge.notification.service.NotificationService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailSenderService emailSenderService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = Constants.QUEUE_NOTIFICATION_EMAIL)
    public void handleEmailNotification(Map<String, Object> message) {
        Long notificationId = null;
        try {
            log.info("Received email notification message: {}", message);

            notificationId = Long.valueOf(message.get("notificationId").toString());
            String payloadJson = (String) message.get("payloadJson");

            EmailPayload emailPayload = objectMapper.readValue(
                    payloadJson,
                    new TypeReference<EmailPayload>() {}
            );

            emailSenderService.sendEmail(emailPayload);
            notificationService.markAsSent(notificationId);

            log.info("Successfully processed email notification: {}", notificationId);
        } catch (Exception e) {
            log.error("Failed to process email notification: {}", notificationId, e);
            if (notificationId != null) {
                notificationService.markAsFailed(notificationId, e.getMessage());
            }
        }
    }

    @RabbitListener(queues = Constants.QUEUE_NOTIFICATION_ADMIN)
    public void handleAdminNotification(Map<String, Object> message) {
        try {
            log.warn("Admin notification received: {}", message);

            String errorType = (String) message.get("errorType");
            String errorMessage = (String) message.get("errorMessage");
            Long entityId = message.get("entityId") != null ?
                    Long.valueOf(message.get("entityId").toString()) : null;

            // In a production system, this would send to admin email or create a ticket
            log.error("ADMIN ALERT - Type: {}, Message: {}, Entity: {}", errorType, errorMessage, entityId);

        } catch (Exception e) {
            log.error("Failed to process admin notification", e);
        }
    }
}
