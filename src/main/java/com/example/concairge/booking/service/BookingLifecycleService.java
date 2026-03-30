package com.example.concairge.booking.service;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.BookingStatus;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingLifecycleService {

    private final BookingRepository bookingRepository;

    @Transactional
    public void approveBooking(Long bookingId, Long ownerId) {
        log.info("Approving booking: {} by owner: {}", bookingId, ownerId);

        Booking booking = bookingRepository.findByIdAndOwnerId(bookingId, ownerId)
                .orElseThrow(() -> new NotFoundException("Booking not found or you don't have permission"));

        if (booking.getStatus() != BookingStatus.PENDING_APPROVAL) {
            throw new BusinessException("Only pending bookings can be approved");
        }

        booking.setStatus(BookingStatus.PAYMENT_PENDING);
        booking.setApprovedAt(LocalDateTime.now());

        bookingRepository.save(booking);
        log.info("Booking approved: {}", bookingId);
    }

    @Transactional
    public void rejectBooking(Long bookingId, Long ownerId, String reason) {
        log.info("Rejecting booking: {} by owner: {}", bookingId, ownerId);

        Booking booking = bookingRepository.findByIdAndOwnerId(bookingId, ownerId)
                .orElseThrow(() -> new NotFoundException("Booking not found or you don't have permission"));

        if (booking.getStatus() != BookingStatus.PENDING_APPROVAL) {
            throw new BusinessException("Only pending bookings can be rejected");
        }

        booking.setStatus(BookingStatus.OWNER_REJECTED);
        booking.setRejectionReason(reason);
        booking.setRejectedAt(LocalDateTime.now());

        bookingRepository.save(booking);
        log.info("Booking rejected: {}", bookingId);
    }

    @Transactional
    public void markAsPaid(Long bookingId) {
        log.info("Marking booking as paid: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.PAYMENT_PENDING) {
            throw new BusinessException("Only bookings pending payment can be marked as paid");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaidAt(LocalDateTime.now());

        bookingRepository.save(booking);
        log.info("Booking marked as paid and confirmed: {}", bookingId);
    }

    @Transactional
    public void startBooking(Long bookingId) {
        log.info("Starting booking: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Only confirmed bookings can be started");
        }

        booking.setStatus(BookingStatus.IN_PROGRESS);
        bookingRepository.save(booking);

        log.info("Booking started: {}", bookingId);
    }

    @Transactional
    public void completeBooking(Long bookingId) {
        log.info("Completing booking: {}", bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
            throw new BusinessException("Only in-progress bookings can be completed");
        }

        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletedAt(LocalDateTime.now());

        bookingRepository.save(booking);
        log.info("Booking completed: {}", bookingId);
    }
}
