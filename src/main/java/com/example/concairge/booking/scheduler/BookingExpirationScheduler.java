package com.example.concairge.booking.scheduler;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.BookingStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpirationScheduler {

    private final BookingRepository bookingRepository;

    @Scheduled(cron = "0 */30 * * * *") // Every 30 minutes
    @Transactional
    public void expirePendingBookings() {
        log.info("Running booking expiration scheduler");

        LocalDateTime now = LocalDateTime.now();
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(now);

        log.info("Found {} expired pending bookings", expiredBookings.size());

        for (Booking booking : expiredBookings) {
            try {
                booking.setStatus(BookingStatus.PAYMENT_EXPIRED);
                bookingRepository.save(booking);
                log.info("Booking expired: {}", booking.getId());

                // TODO: Send expiration notification via NotificationService
            } catch (Exception e) {
                log.error("Failed to expire booking: {}", booking.getId(), e);
            }
        }
    }
}
