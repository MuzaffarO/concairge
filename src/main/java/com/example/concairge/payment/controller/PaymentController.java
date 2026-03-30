package com.example.concairge.payment.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.payment.dto.CreatePaymentResponse;
import com.example.concairge.payment.dto.PaymentStatusResponse;
import com.example.concairge.payment.dto.PaymentWebhookRequest;
import com.example.concairge.payment.dto.RefundResponse;
import com.example.concairge.payment.service.PaymentRetryService;
import com.example.concairge.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing endpoints")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentRetryService retryService;

    @PostMapping("/create/{bookingId}")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Create payment for booking")
    public ResponseEntity<ApiResponse<CreatePaymentResponse>> createPayment(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Create payment request for booking: {}", bookingId);
        CreatePaymentResponse response = paymentService.createPayment(bookingId, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment created successfully", response));
    }

    @GetMapping("/success")
    @Operation(summary = "PayPal payment success callback")
    public ResponseEntity<ApiResponse<Void>> paymentSuccess(
            @RequestParam String paymentId,
            @RequestParam String PayerID
    ) {
        log.info("Payment success callback: paymentId={}, payerId={}", paymentId, PayerID);
        paymentService.executePayment(paymentId, PayerID);
        return ResponseEntity.ok(ApiResponse.successWithMessage("Payment completed successfully"));
    }

    @GetMapping("/cancel")
    @Operation(summary = "PayPal payment cancel callback")
    public ResponseEntity<ApiResponse<Void>> paymentCancel() {
        log.info("Payment cancelled by user");
        return ResponseEntity.ok(ApiResponse.successWithMessage("Payment cancelled"));
    }

    @PostMapping("/webhook")
    @Operation(summary = "PayPal webhook handler")
    public ResponseEntity<Void> handleWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("Received PayPal webhook: {}", request.getEventType());
        // TODO: Implement webhook handling logic
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/status")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get payment status")
    public ResponseEntity<ApiResponse<PaymentStatusResponse>> getPaymentStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Get payment status request for ID: {}", id);
        PaymentStatusResponse response = paymentService.getPaymentStatus(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my payments")
    public ResponseEntity<ApiResponse<Page<PaymentStatusResponse>>> getMyPayments(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Get my payments request for user: {}", currentUser.getId());
        Page<PaymentStatusResponse> response = paymentService.getMyPayments(currentUser.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Retry failed payment")
    public ResponseEntity<ApiResponse<Void>> retryPayment(@PathVariable Long id) {
        log.info("Retry payment request for ID: {}", id);
        retryService.retryFailedPayment(id);
        return ResponseEntity.ok(ApiResponse.successWithMessage("Payment retry scheduled"));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Refund a payment")
    public ResponseEntity<ApiResponse<RefundResponse>> refundPayment(
            @PathVariable Long id,
            @RequestParam String reason
    ) {
        log.info("Refund payment request for ID: {}", id);
        RefundResponse response = paymentService.refundPayment(id, reason);
        return ResponseEntity.ok(ApiResponse.success("Payment refunded successfully", response));
    }
}
