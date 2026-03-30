package com.example.concairge.notification.repository;

import com.example.concairge.common.constants.NotificationStatus;
import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n WHERE n.status = :status AND n.scheduledAt <= :scheduledAt AND n.type = :type ORDER BY n.scheduledAt ASC")
    List<Notification> findByStatusAndScheduledAtBeforeAndType(
            @Param("status") NotificationStatus status,
            @Param("scheduledAt") LocalDateTime scheduledAt,
            @Param("type") NotificationType type
    );

    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Notification> findByStatusAndRetryCountLessThan(NotificationStatus status, Integer maxRetryCount);

    long countByStatusAndType(NotificationStatus status, NotificationType type);
}
