package com.example.concairge.booking.scheduler;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.booking.service.BookingLifecycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RentCompletionScheduler {

    private final BookingRepository bookingRepository;
    private final BookingLifecycleService lifecycleService;

    @Scheduled(cron = "0 0 2 * * *") // Every day at 2 AM
    @Transactional
    public void completeFinishedRentals() {
        log.info("Running rent completion scheduler");

        LocalDate today = LocalDate.now();
        List<Booking> completedBookings = bookingRepository.findCompletedBookings(today);

        log.info("Found {} bookings to complete", completedBookings.size());

        for (Booking booking : completedBookings) {
            try {
                lifecycleService.completeBooking(booking.getId());
                log.info("Booking auto-completed: {}", booking.getId());

                // TODO: Send completion notification via NotificationService
            } catch (Exception e) {
                log.error("Failed to complete booking: {}", booking.getId(), e);
            }
        }
    }
}
