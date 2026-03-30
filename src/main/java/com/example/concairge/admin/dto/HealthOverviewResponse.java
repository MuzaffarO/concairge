package com.example.concairge.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthOverviewResponse {
    private String systemStatus;
    private Long activeBookings;
    private Long totalUsers;
    private Long pendingPayments;
    private Long notificationQueueSize;
}
