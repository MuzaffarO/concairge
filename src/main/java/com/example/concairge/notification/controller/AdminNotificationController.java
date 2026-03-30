package com.example.concairge.notification.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import com.example.concairge.common.constants.NotificationType;
import com.example.concairge.notification.admin.NotificationThreadControlService;
import com.example.concairge.notification.dto.NotificationThreadControlResponse;
import com.example.concairge.notification.entity.NotificationThreadControl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(Constants.API_V1 + "/admin/notification-threads")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Notification", description = "Admin notification thread control APIs")
public class AdminNotificationController {

    private final NotificationThreadControlService threadControlService;

    @GetMapping
    @Operation(summary = "Get all notification thread controls")
    public ApiResponse<List<NotificationThreadControlResponse>> getAllThreadControls() {
        List<NotificationThreadControl> controls = threadControlService.getAllThreadControls();

        List<NotificationThreadControlResponse> response = controls.stream()
                .map(control -> NotificationThreadControlResponse.builder()
                        .id(control.getId())
                        .notificationType(control.getNotificationType())
                        .enabled(control.getEnabled())
                        .maintenanceMode(control.getMaintenanceMode())
                        .updatedBy(control.getUpdatedBy())
                        .updatedAt(control.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(response);
    }

    @PostMapping("/{type}/start")
    @Operation(summary = "Start a notification thread")
    public ApiResponse<NotificationThreadControlResponse> startThread(
            @PathVariable NotificationType type,
            @AuthenticationPrincipal SecurityUser currentUser) {

        NotificationThreadControl control = threadControlService.startThread(type, currentUser.getUsername());

        NotificationThreadControlResponse response = NotificationThreadControlResponse.builder()
                .id(control.getId())
                .notificationType(control.getNotificationType())
                .enabled(control.getEnabled())
                .maintenanceMode(control.getMaintenanceMode())
                .updatedBy(control.getUpdatedBy())
                .updatedAt(control.getUpdatedAt())
                .build();

        return ApiResponse.success(response);
    }

    @PostMapping("/{type}/stop")
    @Operation(summary = "Stop a notification thread")
    public ApiResponse<NotificationThreadControlResponse> stopThread(
            @PathVariable NotificationType type,
            @AuthenticationPrincipal SecurityUser currentUser) {

        NotificationThreadControl control = threadControlService.stopThread(type, currentUser.getUsername());

        NotificationThreadControlResponse response = NotificationThreadControlResponse.builder()
                .id(control.getId())
                .notificationType(control.getNotificationType())
                .enabled(control.getEnabled())
                .maintenanceMode(control.getMaintenanceMode())
                .updatedBy(control.getUpdatedBy())
                .updatedAt(control.getUpdatedAt())
                .build();

        return ApiResponse.success(response);
    }

    @PostMapping("/{type}/maintenance")
    @Operation(summary = "Toggle maintenance mode for a notification thread")
    public ApiResponse<NotificationThreadControlResponse> toggleMaintenance(
            @PathVariable NotificationType type,
            @RequestParam boolean enabled,
            @AuthenticationPrincipal SecurityUser currentUser) {

        NotificationThreadControl control = threadControlService.toggleMaintenance(type, enabled, currentUser.getUsername());

        NotificationThreadControlResponse response = NotificationThreadControlResponse.builder()
                .id(control.getId())
                .notificationType(control.getNotificationType())
                .enabled(control.getEnabled())
                .maintenanceMode(control.getMaintenanceMode())
                .updatedBy(control.getUpdatedBy())
                .updatedAt(control.getUpdatedAt())
                .build();

        return ApiResponse.success(response);
    }
}
