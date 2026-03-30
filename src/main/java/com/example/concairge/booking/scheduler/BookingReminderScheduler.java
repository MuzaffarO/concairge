package com.example.concairge.booking.scheduler;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingReminderScheduler {

    private final BookingRepository bookingRepository;

    @Value("${app.booking.payment-reminder-hours}")
    private int paymentReminderHours;

    @Scheduled(cron = "0 0 * * * *") // Every hour
    @Transactional
    public void sendPaymentReminders() {
        log.info("Running payment reminder scheduler");

        LocalDateTime reminderThreshold = LocalDateTime.now().minusHours(paymentReminderHours);
        List<Booking> bookingsNeedingReminder = bookingRepository.findBookingsNeedingPaymentReminder(reminderThreshold);

        log.info("Found {} bookings needing payment reminder", bookingsNeedingReminder.size());

        for (Booking booking : bookingsNeedingReminder) {
            try {
                // TODO: Send payment reminder notification via NotificationService
                booking.setPaymentReminderSent(true);
                booking.setPaymentReminderSentAt(LocalDateTime.now());
                bookingRepository.save(booking);
                log.info("Payment reminder sent for booking: {}", booking.getId());
            } catch (Exception e) {
                log.error("Failed to send payment reminder for booking: {}", booking.getId(), e);
            }
        }
    }
}
