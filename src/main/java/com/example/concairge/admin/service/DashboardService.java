package com.example.concairge.admin.service;

import com.example.concairge.admin.dto.DashboardOwnerResponse;
import com.example.concairge.admin.dto.DashboardRenterResponse;
import com.example.concairge.apartment.dto.ApartmentAlertResponse;
import com.example.concairge.apartment.dto.ApartmentListItemResponse;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.entity.ApartmentAlert;
import com.example.concairge.apartment.repository.ApartmentAlertRepository;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.BookingStatus;
import com.example.concairge.common.constants.PaymentStatus;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.payment.entity.Payment;
import com.example.concairge.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ApartmentRepository apartmentRepository;
    private final PaymentRepository paymentRepository;
    private final ApartmentAlertRepository alertRepository;

    @Transactional(readOnly = true)
    public DashboardRenterResponse getRenterDashboard(Long userId) {
        log.info("Fetching renter dashboard for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        // Find active booking
        Optional<Booking> activeBookingOpt = bookingRepository.findAll().stream()
                .filter(b -> b.getRenterId().equals(userId) &&
                        (b.getStatus() == BookingStatus.OWNER_APPROVED || b.getStatus() == BookingStatus.PAID))
                .findFirst();

        ApartmentListItemResponse currentApartment = null;
        LocalDate nextPaymentDate = null;

        if (activeBookingOpt.isPresent()) {
            Booking activeBooking = activeBookingOpt.get();
            Apartment apartment = apartmentRepository.findById(activeBooking.getApartmentId()).orElse(null);
            
            if (apartment != null) {
                currentApartment = ApartmentListItemResponse.builder()
                        .id(apartment.getId())
                        .title(apartment.getTitle())
                        .address(apartment.getAddress())
                        .city(apartment.getCity())
                        .state(apartment.getState())
                        .pricePerMonth(apartment.getPricePerMonth())
                        .bedrooms(apartment.getBedrooms())
                        .bathrooms(apartment.getBathrooms())
                        .status(apartment.getStatus())
                        .primaryImageUrl(apartment.getImages().isEmpty() ? null : apartment.getImages().get(0).getImageUrl())
                        .build();
            }

            // Calculate next payment date (1 month after booking end date for recurring rentals)
            nextPaymentDate = activeBooking.getEndDate().plusMonths(1);
        }

        // Calculate total money spent
        List<Payment> userPayments = paymentRepository.findAll().stream()
                .filter(p -> {
                    Booking booking = bookingRepository.findById(p.getBookingId()).orElse(null);
                    return booking != null && booking.getRenterId().equals(userId) 
                            && p.getStatus() == PaymentStatus.APPROVED;
                })
                .collect(Collectors.toList());

        BigDecimal totalMoneySpent = userPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Get active alerts (from apartments the user is renting)
        final Long currentApartmentId = currentApartment == null ? null : currentApartment.getId();
        List<DashboardRenterResponse.AlertInfo> activeAlerts = alertRepository.findAll().stream()
                .filter(alert -> {
                    if (currentApartmentId == null) return false;
                    return alert.getApartment().getId().equals(currentApartmentId);
                })
                .limit(5)
                .map(alert -> DashboardRenterResponse.AlertInfo.builder()
                        .id(alert.getId())
                        .message(alert.getTitle())
                        .severity(alert.getSeverity().name())
                        .date(alert.getCreatedAt() == null ? null : alert.getCreatedAt().toLocalDate())
                        .build())
                .collect(Collectors.toList());

        DashboardRenterResponse.UserInfo userInfo = DashboardRenterResponse.UserInfo.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getLogin())
                .role(user.getRole().name())
                .build();

        return DashboardRenterResponse.builder()
                .userInfo(userInfo)
                .currentApartment(currentApartment)
                .totalMoneySpent(totalMoneySpent)
                .nextPaymentDate(nextPaymentDate)
                .activeAlerts(activeAlerts)
                .chatSessionLink("/api/v1/ai/chat")
                .build();
    }

    @Transactional(readOnly = true)
    public DashboardOwnerResponse getOwnerDashboard(Long userId) {
        log.info("Fetching owner dashboard for user: {}", userId);

        // Get owner's apartments
        List<Apartment> apartments = apartmentRepository.findByOwnerId(userId);

        List<ApartmentListItemResponse> portfolio = apartments.stream()
                .map(apartment -> ApartmentListItemResponse.builder()
                        .id(apartment.getId())
                        .title(apartment.getTitle())
                        .address(apartment.getAddress())
                        .city(apartment.getCity())
                        .state(apartment.getState())
                        .pricePerMonth(apartment.getPricePerMonth())
                        .bedrooms(apartment.getBedrooms())
                        .bathrooms(apartment.getBathrooms())
                        .status(apartment.getStatus())
                        .primaryImageUrl(apartment.getImages().isEmpty() ? null : apartment.getImages().get(0).getImageUrl())
                        .build())
                .collect(Collectors.toList());

        // Get pending booking requests
        List<Long> apartmentIds = apartments.stream().map(Apartment::getId).collect(Collectors.toList());
        
        List<DashboardOwnerResponse.BookingRequestInfo> pendingBookings = bookingRepository.findAll().stream()
                .filter(b -> apartmentIds.contains(b.getApartmentId()) 
                        && b.getStatus() == BookingStatus.REQUESTED)
                .map(booking -> {
                    Apartment apartment = apartmentRepository.findById(booking.getApartmentId()).orElse(null);
                    User renter = userRepository.findById(booking.getRenterId()).orElse(null);
                    
                    return DashboardOwnerResponse.BookingRequestInfo.builder()
                            .bookingId(booking.getId())
                            .apartmentId(booking.getApartmentId())
                            .apartmentTitle(apartment != null ? apartment.getTitle() : "Unknown")
                            .renterName(renter != null ? renter.getLogin() : "Unknown")
                            .startDate(booking.getStartDate())
                            .endDate(booking.getEndDate())
                            .status(booking.getStatus().name())
                            .build();
                })
                .collect(Collectors.toList());

        // Get active alerts for owner's apartments
        List<ApartmentAlertResponse> apartmentAlerts = alertRepository.findAll().stream()
                .filter(alert -> apartmentIds.contains(alert.getApartment().getId()))
                .limit(10)
                .map(alert -> ApartmentAlertResponse.builder()
                        .id(alert.getId())
                        .apartmentId(alert.getApartment().getId())
                        .title(alert.getTitle())
                        .description(alert.getDescription())
                        .severity(alert.getSeverity())
                        .active(alert.getActive())
                        .createdAt(alert.getCreatedAt())
                        .resolvedAt(alert.getResolvedAt())
                        .build())
                .collect(Collectors.toList());

        return DashboardOwnerResponse.builder()
                .apartmentPortfolio(portfolio)
                .pendingBookingRequests(pendingBookings)
                .apartmentAlerts(apartmentAlerts)
                .build();
    }
}
