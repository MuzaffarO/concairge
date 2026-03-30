package com.example.concairge.admin.dto;

import com.example.concairge.apartment.dto.ApartmentListItemResponse;
import com.example.concairge.apartment.dto.ApartmentAlertResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRenterResponse {
    private UserInfo userInfo;
    private ApartmentListItemResponse currentApartment;
    private BigDecimal totalMoneySpent;
    private LocalDate nextPaymentDate;
    private List<AlertInfo> activeAlerts;
    private String chatSessionLink;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String email;
        private String name;
        private String role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertInfo {
        private Long id;
        private String message;
        private String severity;
        private LocalDate date;
    }
}
