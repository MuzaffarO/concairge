package com.example.concairge.notification.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import com.example.concairge.notification.dto.NotificationResponse;
import com.example.concairge.notification.entity.Notification;
import com.example.concairge.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_V1 + "/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification", description = "Notification management APIs")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's notifications")
    public ApiResponse<Page<NotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE));
        Page<Notification> notifications = notificationService.getUserNotifications(currentUser.getId(), pageable);

        Page<NotificationResponse> response = notifications.map(notification ->
                NotificationResponse.builder()
                        .id(notification.getId())
                        .userId(notification.getUserId())
                        .type(notification.getType())
                        .channel(notification.getChannel())
                        .status(notification.getStatus())
                        .scheduledAt(notification.getScheduledAt())
                        .sentAt(notification.getSentAt())
                        .retryCount(notification.getRetryCount())
                        .errorMessage(notification.getErrorMessage())
                        .createdAt(notification.getCreatedAt())
                        .build()
        );

        return ApiResponse.success(response);
    }
}
