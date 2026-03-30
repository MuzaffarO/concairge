package com.example.concairge.payment.scheduler;

import com.example.concairge.payment.entity.Payment;
import com.example.concairge.payment.repository.PaymentRepository;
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
public class PaymentRetryScheduler {

    private final PaymentRepository paymentRepository;

    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    @Transactional
    public void retryFailedPayments() {
        log.info("Running payment retry scheduler");

        LocalDateTime now = LocalDateTime.now();
        List<Payment> paymentsToRetry = paymentRepository.findPaymentsForRetry(now);

        log.info("Found {} payments to retry", paymentsToRetry.size());

        for (Payment payment : paymentsToRetry) {
            try {
                // TODO: Implement actual payment retry logic
                log.info("Retrying payment: {}, attempt: {}", payment.getId(), payment.getAttemptNumber() + 1);
            } catch (Exception e) {
                log.error("Failed to retry payment: {}", payment.getId(), e);
            }
        }
    }
}
