package com.example.concairge.notification.admin;

import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.notification.entity.NotificationThreadControl;
import com.example.concairge.notification.repository.NotificationThreadControlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationThreadControlService {

    private final NotificationThreadControlRepository threadControlRepository;

    @Transactional
    public NotificationThreadControl startThread(NotificationType notificationType, String updatedBy) {
        log.info("Starting notification thread: {} by: {}", notificationType, updatedBy);

        NotificationThreadControl control = threadControlRepository
                .findByNotificationType(notificationType)
                .orElseGet(() -> {
                    NotificationThreadControl newControl = NotificationThreadControl.builder()
                            .notificationType(notificationType)
                            .enabled(true)
                            .maintenanceMode(false)
                            .build();
                    return newControl;
                });

        control.setEnabled(true);
        control.setUpdatedBy(updatedBy);

        return threadControlRepository.save(control);
    }

    @Transactional
    public NotificationThreadControl stopThread(NotificationType notificationType, String updatedBy) {
        log.info("Stopping notification thread: {} by: {}", notificationType, updatedBy);

        NotificationThreadControl control = threadControlRepository
                .findByNotificationType(notificationType)
                .orElseThrow(() -> new NotFoundException("Thread control not found for type: " + notificationType));

        control.setEnabled(false);
        control.setUpdatedBy(updatedBy);

        return threadControlRepository.save(control);
    }

    @Transactional
    public NotificationThreadControl toggleMaintenance(NotificationType notificationType, boolean maintenanceMode, String updatedBy) {
        log.info("Toggling maintenance mode for thread: {} to: {} by: {}", notificationType, maintenanceMode, updatedBy);

        NotificationThreadControl control = threadControlRepository
                .findByNotificationType(notificationType)
                .orElseThrow(() -> new NotFoundException("Thread control not found for type: " + notificationType));

        control.setMaintenanceMode(maintenanceMode);
        control.setUpdatedBy(updatedBy);

        return threadControlRepository.save(control);
    }

    @Transactional(readOnly = true)
    public List<NotificationThreadControl> getAllThreadControls() {
        log.debug("Fetching all thread controls");
        return threadControlRepository.findAll();
    }

    @Transactional(readOnly = true)
    public NotificationThreadControl getThreadControl(NotificationType notificationType) {
        return threadControlRepository.findByNotificationType(notificationType)
                .orElse(null);
    }
}
