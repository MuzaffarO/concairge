package com.example.concairge.admin.dto;

import com.example.concairge.apartment.dto.ApartmentListItemResponse;
import com.example.concairge.apartment.dto.ApartmentAlertResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOwnerResponse {
    private List<ApartmentListItemResponse> apartmentPortfolio;
    private List<BookingRequestInfo> pendingBookingRequests;
    private List<ApartmentAlertResponse> apartmentAlerts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingRequestInfo {
        private Long bookingId;
        private Long apartmentId;
        private String apartmentTitle;
        private String renterName;
        private LocalDate startDate;
        private LocalDate endDate;
        private String status;
    }
}
