package com.example.concairge.notification.repository;

import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.notification.entity.NotificationThreadControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationThreadControlRepository extends JpaRepository<NotificationThreadControl, Long> {

    Optional<NotificationThreadControl> findByNotificationType(NotificationType notificationType);

    boolean existsByNotificationType(NotificationType notificationType);
}
