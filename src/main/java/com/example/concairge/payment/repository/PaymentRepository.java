package com.example.concairge.payment.repository;

import com.example.concairge.common.constants.PaymentStatus;
import com.example.concairge.payment.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByPaypalPaymentId(String paypalPaymentId);

    Page<Payment> findByUserId(Long userId, Pageable pageable);

    List<Payment> findByUserIdAndStatus(Long userId, PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' AND " +
           "p.attemptNumber < p.maxRetryAttempts AND p.nextRetryAt <= :now")
    List<Payment> findPaymentsForRetry(@Param("now") LocalDateTime now);

    long countByUserIdAndStatus(Long userId, PaymentStatus status);

    long countByStatus(PaymentStatus status);

    boolean existsByBookingId(Long bookingId);
}
