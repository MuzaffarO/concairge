package com.example.concairge.admin.service;

import com.example.concairge.admin.dto.AuditResponse;
import com.example.concairge.admin.dto.ErrorListResponse;
import com.example.concairge.admin.dto.HealthOverviewResponse;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.audit.AuditLog;
import com.example.concairge.common.audit.AuditLogRepository;
import com.example.concairge.common.constants.BookingStatus;
import com.example.concairge.common.constants.NotificationStatus;
import com.example.concairge.common.constants.PaymentStatus;
import com.example.concairge.notification.entity.Notification;
import com.example.concairge.notification.repository.NotificationRepository;
import com.example.concairge.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public HealthOverviewResponse getHealthOverview() {
        log.info("Fetching health overview");

        long totalUsers = userRepository.count();
        long activeBookings = bookingRepository.countByStatus(BookingStatus.OWNER_APPROVED);
        long pendingPayments = paymentRepository.countByStatus(PaymentStatus.PENDING);
        long notificationQueueSize = notificationRepository.countByStatusAndType(
                NotificationStatus.PENDING, null);

        return HealthOverviewResponse.builder()
                .systemStatus("HEALTHY")
                .totalUsers(totalUsers)
                .activeBookings(activeBookings)
                .pendingPayments(pendingPayments)
                .notificationQueueSize(notificationQueueSize)
                .build();
    }

    @Transactional(readOnly = true)
    public ErrorListResponse getErrors() {
        log.info("Fetching error list");

        List<Notification> failedNotifications = notificationRepository
                .findByStatusAndRetryCountLessThan(NotificationStatus.FAILED, 999);

        List<ErrorListResponse.ErrorEntry> errors = failedNotifications.stream()
                .map(notification -> ErrorListResponse.ErrorEntry.builder()
                        .timestamp(notification.getCreatedAt())
                        .errorType("NOTIFICATION_FAILURE")
                        .message(notification.getErrorMessage())
                        .entityId(notification.getId())
                        .build())
                .collect(Collectors.toList());

        return ErrorListResponse.builder()
                .errors(errors)
                .build();
    }

    @Transactional(readOnly = true)
    public AuditResponse getAuditLogs(int limit) {
        log.info("Fetching audit logs with limit: {}", limit);

        List<AuditLog> logs = auditLogRepository.findAll(PageRequest.of(0, limit)).getContent();

        List<AuditResponse.AuditEntry> entries = logs.stream()
                .map(log -> AuditResponse.AuditEntry.builder()
                        .id(log.getId())
                        .timestamp(log.getCreatedAt())
                        .actor(log.getActorUserId() == null ? null : String.valueOf(log.getActorUserId()))
                        .action(log.getAction())
                        .entityType(log.getEntityType())
                        .entityId(log.getEntityId())
                        .build())
                .collect(Collectors.toList());

        return AuditResponse.builder()
                .auditLogs(entries)
                .build();
    }
}
