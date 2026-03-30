package com.example.concairge.notification.entity;

import com.example.concairge.common.constants.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_thread_control", indexes = {
        @Index(name = "idx_notification_type", columnList = "notification_type", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationThreadControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, unique = true, length = 50)
    private NotificationType notificationType;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(name = "maintenance_mode", nullable = false)
    private Boolean maintenanceMode = false;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
