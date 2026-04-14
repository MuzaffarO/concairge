package com.example.concairge.integration;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.*;
import com.example.concairge.common.util.JwtUtil;
import com.example.concairge.payment.dto.PaymentWebhookRequest;
import com.example.concairge.payment.entity.Payment;
import com.example.concairge.payment.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PaymentFlowIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApartmentRepository apartmentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private User renter;
    private User owner;
    private Apartment apartment;
    private Booking booking;
    private String renterToken;

    @BeforeEach
    public void setup() {
        // Create users
        renter = User.builder()
                .email("renter.payment@test.com")
                .login("renter_payment")
                .passwordHash("$2a$10$test")
                .role(UserRole.RENTER)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();
        renter = userRepository.save(renter);
        renterToken = jwtUtil.generateToken(renter.getLogin(), renter.getRole().name());

        owner = User.builder()
                .email("owner.payment@test.com")
                .login("owner_payment")
                .passwordHash("$2a$10$test")
                .role(UserRole.PROPERTY_OWNER)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();
        owner = userRepository.save(owner);

        // Create apartment
        apartment = Apartment.builder()
                .ownerId(owner.getId())
                .title("Payment Test Apartment")
                .description("For payment testing")
                .address("456 Payment Street")
                .city("New York")
                .state("NY")
                .country("USA")
                .pricePerMonth(BigDecimal.valueOf(3000))
                .bedrooms(2)
                .bathrooms(1)
                .status(ApartmentStatus.AVAILABLE)
                .sourceType(SourceType.MANUAL)
                .viewCount(0)
                .build();
        apartment = apartmentRepository.save(apartment);

        // Create approved booking
        booking = Booking.builder()
                .apartmentId(apartment.getId())
                .renterId(renter.getId())
                .ownerId(owner.getId())
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusMonths(1).plusDays(10))
                .totalPrice(BigDecimal.valueOf(3000))
                .status(BookingStatus.PAYMENT_PENDING)
                .approvedAt(LocalDateTime.now())
                .isProlongation(false)
                .paymentReminderSent(false)
                .build();
        booking = bookingRepository.save(booking);
    }

    @Test
    public void testCompletePaymentFlow() throws Exception {
        // Step 1: Create payment for the booking
        mockMvc.perform(post("/api/v1/payments/create/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.paymentId").exists());

        // Verify payment was created
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getBookingId().equals(booking.getId()))
                .findFirst()
                .orElse(null);

        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(3000));
        assertThat(payment.getUserId()).isEqualTo(renter.getId());

        // Step 2: Simulate PayPal webhook for successful payment
        PaymentWebhookRequest webhookRequest = PaymentWebhookRequest.builder()
                .eventType("PAYMENT.CAPTURE.COMPLETED")
                .paymentId(payment.getPaypalPaymentId())
                .payerId("PAYER-TEST-1")
                .status("COMPLETED")
                .build();

        mockMvc.perform(post("/api/v1/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(webhookRequest)))
                .andExpect(status().isOk());

        // Verify payment status changed to COMPLETED
        payment = paymentRepository.findById(payment.getId()).orElse(null);
        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.COMPLETED);

        // Verify booking status changed to CONFIRMED
        booking = bookingRepository.findById(booking.getId()).orElse(null);
        assertThat(booking).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.getPaidAt()).isNotNull();

        // Step 3: Get payment status
        mockMvc.perform(get("/api/v1/payments/" + payment.getId() + "/status")
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));
    }

    @Test
    public void testPaymentFailureAndRetry() throws Exception {
        // Step 1: Create payment
        mockMvc.perform(post("/api/v1/payments/create/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isCreated());

        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getBookingId().equals(booking.getId()))
                .findFirst()
                .orElse(null);

        assertThat(payment).isNotNull();

        // Step 2: Simulate failed payment webhook
        PaymentWebhookRequest failureWebhook = PaymentWebhookRequest.builder()
                .eventType("PAYMENT.CAPTURE.DENIED")
                .paymentId(payment.getPaypalPaymentId())
                .status("DENIED")
                .build();

        mockMvc.perform(post("/api/v1/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(failureWebhook)))
                .andExpect(status().isOk());

        // Verify payment status changed to FAILED
        payment = paymentRepository.findById(payment.getId()).orElse(null);
        assertThat(payment).isNotNull();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);

        // Verify booking status is still PAYMENT_PENDING (not changed to CONFIRMED)
        booking = bookingRepository.findById(booking.getId()).orElse(null);
        assertThat(booking).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PAYMENT_PENDING);

        // Step 3: Retry payment - create new payment
        mockMvc.perform(post("/api/v1/payments/create/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().is4xxClientError());
    }

    @Test
    public void testRefundFlow() throws Exception {
        // Setup: Create and approve a payment
        mockMvc.perform(post("/api/v1/payments/create/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isCreated());

        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getBookingId().equals(booking.getId()))
                .findFirst()
                .orElse(null);

        // Approve the payment via webhook
        PaymentWebhookRequest approvalWebhook = PaymentWebhookRequest.builder()
                .eventType("PAYMENT.CAPTURE.COMPLETED")
                .paymentId(payment.getPaypalPaymentId())
                .payerId("PAYER-TEST-2")
                .status("COMPLETED")
                .build();

        mockMvc.perform(post("/api/v1/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approvalWebhook)))
                .andExpect(status().isOk());

        // Now test refund - Note: This would need admin token in real scenario
        // For test purposes, we'll verify the refund endpoint exists and requires auth
        mockMvc.perform(post("/api/v1/payments/" + payment.getId() + "/refund")
                        .param("reason", "Test refund")
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().is4xxClientError()); // Should fail - not admin
    }

    @Test
    public void testGetUserPayments() throws Exception {
        // Create a payment
        mockMvc.perform(post("/api/v1/payments/create/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isCreated());

        // Get user's payments
        mockMvc.perform(get("/api/v1/payments/my")
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].bookingId").value(booking.getId()));
    }
}
