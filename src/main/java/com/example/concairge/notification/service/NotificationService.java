package com.example.concairge.notification.service;

import com.example.concairge.common.constants.NotificationChannel;
import com.example.concairge.common.constants.NotificationStatus;
import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.notification.dto.EmailPayload;
import com.example.concairge.notification.entity.Notification;
import com.example.concairge.notification.repository.NotificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public Notification createNotification(Long userId, NotificationType type, NotificationChannel channel,
                                          EmailPayload payload, LocalDateTime scheduledAt) {
        try {
            log.info("Creating notification for user: {}, type: {}", userId, type);

            String payloadJson = objectMapper.writeValueAsString(payload);

            Notification notification = Notification.builder()
                    .userId(userId)
                    .type(type)
                    .channel(channel)
                    .payloadJson(payloadJson)
                    .status(NotificationStatus.PENDING)
                    .scheduledAt(scheduledAt != null ? scheduledAt : LocalDateTime.now())
                    .retryCount(0)
                    .build();

            notification = notificationRepository.save(notification);
            log.info("Created notification with id: {}", notification.getId());

            return notification;

        } catch (Exception e) {
            log.error("Failed to create notification for user: {}", userId, e);
            throw new RuntimeException("Failed to create notification", e);
        }
    }

    @Transactional
    public void markAsSent(Long notificationId) {
        log.info("Marking notification as sent: {}", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));

        notification.setStatus(NotificationStatus.SENT);
        notification.setSentAt(LocalDateTime.now());
        notification.setErrorMessage(null);

        notificationRepository.save(notification);
        log.info("Notification marked as sent: {}", notificationId);
    }

    @Transactional
    public void markAsFailed(Long notificationId, String errorMessage) {
        log.warn("Marking notification as failed: {}, error: {}", notificationId, errorMessage);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));

        notification.setStatus(NotificationStatus.FAILED);
        notification.setRetryCount(notification.getRetryCount() + 1);
        notification.setErrorMessage(errorMessage);

        // If retry count is less than max, set back to PENDING for retry
        if (notification.getRetryCount() < 3) {
            notification.setStatus(NotificationStatus.PENDING);
            // Schedule retry with exponential backoff
            notification.setScheduledAt(LocalDateTime.now().plusMinutes(notification.getRetryCount() * 5L));
        }

        notificationRepository.save(notification);
        log.info("Notification marked as failed with retry count: {}", notification.getRetryCount());
    }

    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        log.debug("Fetching notifications for user: {}", userId);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long countPendingNotifications(NotificationType type) {
        return notificationRepository.countByStatusAndType(NotificationStatus.PENDING, type);
    }
}
