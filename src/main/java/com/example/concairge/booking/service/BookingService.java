package com.example.concairge.booking.service;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.booking.dto.BookingResponse;
import com.example.concairge.booking.dto.CreateBookingRequest;
import com.example.concairge.booking.dto.ProlongBookingRequest;
import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.mapper.BookingMapper;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.ApartmentStatus;
import com.example.concairge.common.constants.BookingStatus;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.ConflictException;
import com.example.concairge.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ApartmentRepository apartmentRepository;
    private final BookingMapper mapper;

    @Transactional
    public BookingResponse createBooking(Long renterId, CreateBookingRequest request) {
        log.info("Creating booking for renter: {}, apartment: {}", renterId, request.getApartmentId());

        validateBookingDates(request.getStartDate(), request.getEndDate());

        Apartment apartment = apartmentRepository.findById(request.getApartmentId())
                .orElseThrow(() -> new NotFoundException("Apartment not found"));

        if (apartment.getStatus() != ApartmentStatus.AVAILABLE) {
            throw new BusinessException("Apartment is not available for booking");
        }

        if (apartment.getOwnerId().equals(renterId)) {
            throw new BusinessException("Cannot book your own apartment");
        }

        checkForOverlappingBookings(request.getApartmentId(), request.getStartDate(), request.getEndDate());

        BigDecimal totalPrice = calculateTotalPrice(apartment.getPricePerMonth(), request.getStartDate(), request.getEndDate());

        Booking booking = Booking.builder()
                .apartmentId(request.getApartmentId())
                .renterId(renterId)
                .ownerId(apartment.getOwnerId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalPrice(totalPrice)
                .securityDeposit(apartment.getSecurityDeposit())
                .status(BookingStatus.PENDING_APPROVAL)
                .isProlongation(false)
                .paymentReminderSent(false)
                .build();

        booking = bookingRepository.save(booking);
        log.info("Booking created with ID: {}", booking.getId());

        return mapper.toResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        if (!booking.getRenterId().equals(userId) && !booking.getOwnerId().equals(userId)) {
            throw new BusinessException("You don't have permission to view this booking");
        }

        return mapper.toResponse(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookingsAsRenter(Long renterId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return bookingRepository.findByRenterId(renterId, pageable)
                .map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookingsAsOwner(Long ownerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return bookingRepository.findByOwnerId(ownerId, pageable)
                .map(mapper::toResponse);
    }

    @Transactional
    public BookingResponse prolongBooking(Long bookingId, Long renterId, ProlongBookingRequest request) {
        log.info("Prolonging booking: {} by renter: {}", bookingId, renterId);

        Booking existingBooking = bookingRepository.findByIdAndRenterId(bookingId, renterId)
                .orElseThrow(() -> new NotFoundException("Booking not found or you don't have permission"));

        if (existingBooking.getStatus() != BookingStatus.IN_PROGRESS &&
            existingBooking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Can only prolong confirmed or in-progress bookings");
        }

        if (request.getNewEndDate().isBefore(existingBooking.getEndDate()) ||
            request.getNewEndDate().isEqual(existingBooking.getEndDate())) {
            throw new BusinessException("New end date must be after current end date");
        }

        checkForOverlappingBookings(existingBooking.getApartmentId(),
                existingBooking.getEndDate().plusDays(1), request.getNewEndDate());

        Apartment apartment = apartmentRepository.findById(existingBooking.getApartmentId())
                .orElseThrow(() -> new NotFoundException("Apartment not found"));

        BigDecimal additionalPrice = calculateTotalPrice(apartment.getPricePerMonth(),
                existingBooking.getEndDate().plusDays(1), request.getNewEndDate());

        Booking prolongation = Booking.builder()
                .apartmentId(existingBooking.getApartmentId())
                .renterId(renterId)
                .ownerId(existingBooking.getOwnerId())
                .startDate(existingBooking.getEndDate().plusDays(1))
                .endDate(request.getNewEndDate())
                .totalPrice(additionalPrice)
                .securityDeposit(BigDecimal.ZERO)
                .status(BookingStatus.PENDING_APPROVAL)
                .isProlongation(true)
                .parentBookingId(bookingId)
                .paymentReminderSent(false)
                .build();

        prolongation = bookingRepository.save(prolongation);
        log.info("Booking prolongation created with ID: {}", prolongation.getId());

        return mapper.toResponse(prolongation);
    }

    @Transactional
    public void cancelBooking(Long bookingId, Long renterId) {
        log.info("Cancelling booking: {} by renter: {}", bookingId, renterId);

        Booking booking = bookingRepository.findByIdAndRenterId(bookingId, renterId)
                .orElseThrow(() -> new NotFoundException("Booking not found or you don't have permission"));

        if (booking.getStatus() == BookingStatus.COMPLETED ||
            booking.getStatus() == BookingStatus.CANCELLED ||
            booking.getStatus() == BookingStatus.OWNER_REJECTED) {
            throw new BusinessException("Cannot cancel booking in " + booking.getStatus() + " status");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());

        bookingRepository.save(booking);
        log.info("Booking cancelled: {}", bookingId);
    }

    private void validateBookingDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Start date cannot be in the past");
        }
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new BusinessException("End date must be after start date");
        }
    }

    private void checkForOverlappingBookings(Long apartmentId, LocalDate startDate, LocalDate endDate) {
        List<Booking> overlapping = bookingRepository.findOverlappingBookings(apartmentId, startDate, endDate);
        if (!overlapping.isEmpty()) {
            throw new ConflictException("OVERLAPPING_BOOKING", "Selected dates overlap with existing booking");
        }
    }

    private BigDecimal calculateTotalPrice(BigDecimal pricePerMonth, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal dailyRate = pricePerMonth.divide(BigDecimal.valueOf(30), 2, RoundingMode.HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(days));
    }
}
