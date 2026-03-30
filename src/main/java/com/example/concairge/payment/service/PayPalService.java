package com.example.concairge.payment.service;

import com.example.concairge.payment.dto.CreatePaymentResponse;
import com.example.concairge.payment.entity.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayPalService {

    // TODO: Implement actual PayPal SDK integration when PayPal credentials are available
    // This is a stub implementation for compilation purposes

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public CreatePaymentResponse createPayment(Payment paymentEntity) {
        // Mock implementation for now
        log.warn("Using mock PayPal service - implement actual PayPal SDK when credentials are available");

        String mockPaymentId = "PAY-" + UUID.randomUUID().toString();
        String mockApprovalUrl = baseUrl + "/api/v1/payments/approve/" + mockPaymentId;

        return CreatePaymentResponse.builder()
                .paypalPaymentId(mockPaymentId)
                .approvalUrl(mockApprovalUrl)
                .build();
    }

    public void executePayment(String paymentId, String payerId) {
        // Mock implementation
        log.info("Mock executing payment: {} for payer: {}", paymentId, payerId);
    }

    public String refundPayment(String paymentId, java.math.BigDecimal amount) {
        // Mock implementation
        log.info("Mock refunding payment: {} amount: {}", paymentId, amount);
        return "REFUND-" + UUID.randomUUID().toString();
    }
}
