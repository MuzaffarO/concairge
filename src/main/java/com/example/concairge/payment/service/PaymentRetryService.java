package com.example.concairge.payment.service;

import com.example.concairge.common.constants.PaymentStatus;
import com.example.concairge.payment.entity.Payment;
import com.example.concairge.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentRetryService {

    private final PaymentRepository paymentRepository;

    @Value("${app.payment.retry.delays[0]}")
    private long firstRetryDelay;

    @Value("${app.payment.retry.delays[1]}")
    private long secondRetryDelay;

    @Value("${app.payment.retry.delays[2]}")
    private long thirdRetryDelay;

    @Transactional
    public void retryFailedPayment(Long paymentId) {
        log.info("Retrying failed payment: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.canRetry()) {
            log.warn("Payment {} has exceeded max retry attempts", paymentId);
            return;
        }

        payment.incrementAttempt();
        payment.setNextRetryAt(calculateNextRetryTime(payment.getAttemptNumber()));
        payment.setStatus(PaymentStatus.PENDING_RETRY);

        paymentRepository.save(payment);
        log.info("Payment {} scheduled for retry attempt {}", paymentId, payment.getAttemptNumber());
    }

    private LocalDateTime calculateNextRetryTime(int attemptNumber) {
        long delayMillis = switch (attemptNumber) {
            case 1 -> firstRetryDelay;
            case 2 -> secondRetryDelay;
            case 3 -> thirdRetryDelay;
            default -> 900000L; // 15 minutes default
        };

        return LocalDateTime.now().plusSeconds(delayMillis / 1000);
    }
}
