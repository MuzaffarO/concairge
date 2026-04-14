package com.example.concairge.payment.service;

import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.booking.service.BookingLifecycleService;
import com.example.concairge.common.constants.BookingStatus;
import com.example.concairge.common.constants.PaymentStatus;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.payment.dto.CreatePaymentResponse;
import com.example.concairge.payment.dto.PaymentWebhookRequest;
import com.example.concairge.payment.dto.PaymentStatusResponse;
import com.example.concairge.payment.dto.RefundResponse;
import com.example.concairge.payment.entity.Payment;
import com.example.concairge.payment.mapper.PaymentMapper;
import com.example.concairge.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingLifecycleService bookingLifecycleService;
    private final PayPalService payPalService;
    private final PaymentMapper mapper;

    @Transactional
    public CreatePaymentResponse createPayment(Long bookingId, Long userId) {
        log.info("Creating payment for booking: {} by user: {}", bookingId, userId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));

        if (!booking.getRenterId().equals(userId)) {
            throw new BusinessException("You don't have permission to pay for this booking");
        }

        if (booking.getStatus() != BookingStatus.PAYMENT_PENDING) {
            throw new BusinessException("Booking is not in pending payment status");
        }

        if (paymentRepository.existsByBookingId(bookingId)) {
            throw new BusinessException("Payment already exists for this booking");
        }

        Payment payment = Payment.builder()
                .bookingId(bookingId)
                .userId(userId)
                .amount(booking.getTotalPrice())
                .currency("USD")
                .status(PaymentStatus.PENDING)
                .attemptNumber(0)
                .maxRetryAttempts(3)
                .build();

        payment = paymentRepository.save(payment);

        try {
            CreatePaymentResponse paypalResponse = payPalService.createPayment(payment);
            payment.setPaypalPaymentId(paypalResponse.getPaypalPaymentId());
            payment.setStatus(PaymentStatus.CREATED);
            paymentRepository.save(payment);

            log.info("Payment created with ID: {}", payment.getId());
            return CreatePaymentResponse.builder()
                    .paymentId(payment.getId())
                    .paypalPaymentId(paypalResponse.getPaypalPaymentId())
                    .approvalUrl(paypalResponse.getApprovalUrl())
                    .build();

        } catch (Exception e) {
            log.error("Failed to create PayPal payment", e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setLastError(e.getMessage());
            paymentRepository.save(payment);
            throw new BusinessException("Failed to create payment: " + e.getMessage());
        }
    }

    @Transactional
    public void executePayment(String paypalPaymentId, String payerId) {
        log.info("Executing payment: {} with payer: {}", paypalPaymentId, payerId);

        Payment payment = paymentRepository.findByPaypalPaymentId(paypalPaymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        try {
            payPalService.executePayment(paypalPaymentId, payerId);

            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaypalPayerId(payerId);
            paymentRepository.save(payment);

            bookingLifecycleService.markAsPaid(payment.getBookingId());

            log.info("Payment executed successfully: {}", payment.getId());

        } catch (Exception e) {
            log.error("Failed to execute PayPal payment", e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setLastError(e.getMessage());
            paymentRepository.save(payment);
            throw new BusinessException("Failed to execute payment: " + e.getMessage());
        }
    }

    @Transactional
    public void handleWebhook(PaymentWebhookRequest request) {
        log.info("Handling payment webhook eventType={} paymentId={} status={}",
                request.getEventType(), request.getPaymentId(), request.getStatus());

        Payment payment = paymentRepository.findByPaypalPaymentId(request.getPaymentId())
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        String eventType = request.getEventType() == null ? "" : request.getEventType().toUpperCase();
        String status = request.getStatus() == null ? "" : request.getStatus().toUpperCase();

        if ("PAYMENT.CAPTURE.COMPLETED".equals(eventType) || "COMPLETED".equals(status)) {
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaypalPayerId(request.getPayerId());
            payment.setLastError(null);
            paymentRepository.save(payment);
            bookingLifecycleService.markAsPaid(payment.getBookingId());
            return;
        }

        if ("PAYMENT.CAPTURE.DENIED".equals(eventType) || "DENIED".equals(status) || "FAILED".equals(status)) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setLastError("Payment denied by provider");
            paymentRepository.save(payment);
            return;
        }

        log.info("Ignoring webhook event. eventType={} status={}", request.getEventType(), request.getStatus());
    }

    @Transactional(readOnly = true)
    public PaymentStatusResponse getPaymentStatus(Long paymentId, Long userId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        if (!payment.getUserId().equals(userId)) {
            throw new BusinessException("You don't have permission to view this payment");
        }

        return mapper.toStatusResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentStatusResponse> getMyPayments(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return paymentRepository.findByUserId(userId, pageable)
                .map(mapper::toStatusResponse);
    }

    @Transactional
    public RefundResponse refundPayment(Long paymentId, String reason) {
        log.info("Refunding payment: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new BusinessException("Only completed payments can be refunded");
        }

        try {
            String refundId = payPalService.refundPayment(payment.getPaypalPaymentId(), payment.getAmount());

            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundId(refundId);
            payment.setRefundAmount(payment.getAmount());
            payment.setRefundReason(reason);
            payment.setRefundedAt(LocalDateTime.now());
            paymentRepository.save(payment);

            log.info("Payment refunded successfully: {}", paymentId);

            return RefundResponse.builder()
                    .paymentId(paymentId)
                    .refundId(refundId)
                    .refundAmount(payment.getAmount())
                    .refundReason(reason)
                    .refundedAt(payment.getRefundedAt())
                    .build();

        } catch (Exception e) {
            log.error("Failed to refund payment", e);
            throw new BusinessException("Failed to refund payment: " + e.getMessage());
        }
    }
}
