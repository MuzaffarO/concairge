package com.example.concairge.notification.dto;

import com.example.concairge.common.constants.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationThreadControlResponse {
    private Long id;
    private NotificationType notificationType;
    private Boolean enabled;
    private Boolean maintenanceMode;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
