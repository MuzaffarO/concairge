package com.example.concairge.integration;

import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.booking.dto.BookingApprovalRequest;
import com.example.concairge.booking.dto.CreateBookingRequest;
import com.example.concairge.booking.entity.Booking;
import com.example.concairge.booking.repository.BookingRepository;
import com.example.concairge.common.constants.*;
import com.example.concairge.common.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class BookingFlowIntegrationTest extends BaseIntegrationTest {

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
    private JwtUtil jwtUtil;

    private User renter;
    private User owner;
    private Apartment apartment;
    private String renterToken;
    private String ownerToken;

    @BeforeEach
    public void setup() {
        // Create renter user
        renter = User.builder()
                .email("renter@test.com")
                .login("renter")
                .passwordHash("$2a$10$abcdefghijklmnopqrstuvwxyz")
                .role(UserRole.RENTER)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();
        renter = userRepository.save(renter);
        renterToken = jwtUtil.generateToken(renter.getLogin(), renter.getId(), renter.getRole().name());

        // Create owner user
        owner = User.builder()
                .email("owner@test.com")
                .login("owner")
                .passwordHash("$2a$10$abcdefghijklmnopqrstuvwxyz")
                .role(UserRole.PROPERTY_OWNER)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();
        owner = userRepository.save(owner);
        ownerToken = jwtUtil.generateToken(owner.getLogin(), owner.getId(), owner.getRole().name());

        // Create apartment
        apartment = Apartment.builder()
                .ownerId(owner.getId())
                .title("Test Apartment")
                .description("A nice test apartment")
                .address("123 Test Street")
                .city("New York")
                .state("NY")
                .country("USA")
                .pricePerMonth(BigDecimal.valueOf(2000))
                .bedrooms(2)
                .bathrooms(1)
                .status(ApartmentStatus.AVAILABLE)
                .sourceType(SourceType.MANUAL)
                .viewCount(0)
                .build();
        apartment = apartmentRepository.save(apartment);
    }

    @Test
    public void testCompleteBookingFlow() throws Exception {
        // Step 1: Renter creates a booking request
        CreateBookingRequest createRequest = CreateBookingRequest.builder()
                .apartmentId(apartment.getId())
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusMonths(1).plusDays(7))
                .build();

        mockMvc.perform(post("/api/v1/bookings")
                        .header("Authorization", "Bearer " + renterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("REQUESTED"));

        // Verify booking was created with REQUESTED status
        Booking booking = bookingRepository.findAll().stream()
                .filter(b -> b.getRenterId().equals(renter.getId()))
                .findFirst()
                .orElse(null);
        
        assertThat(booking).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.REQUESTED);
        assertThat(booking.getRenterId()).isEqualTo(renter.getId());
        assertThat(booking.getOwnerId()).isEqualTo(owner.getId());

        // Step 2: Owner approves the booking
        BookingApprovalRequest approvalRequest = BookingApprovalRequest.builder()
                .approved(true)
                .build();

        mockMvc.perform(post("/api/v1/bookings/" + booking.getId() + "/approve")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approvalRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // Verify booking status changed to OWNER_APPROVED
        booking = bookingRepository.findById(booking.getId()).orElse(null);
        assertThat(booking).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.OWNER_APPROVED);
        assertThat(booking.getApprovedAt()).isNotNull();

        // Step 3: Check that apartment status hasn't changed to RENTED yet (waiting for payment)
        apartment = apartmentRepository.findById(apartment.getId()).orElse(null);
        assertThat(apartment).isNotNull();
        assertThat(apartment.getStatus()).isEqualTo(ApartmentStatus.AVAILABLE);

        // Step 4: Get booking details
        mockMvc.perform(get("/api/v1/bookings/" + booking.getId())
                        .header("Authorization", "Bearer " + renterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(booking.getId()))
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
    }

    @Test
    public void testBookingRejectionFlow() throws Exception {
        // Step 1: Renter creates a booking request
        CreateBookingRequest createRequest = CreateBookingRequest.builder()
                .apartmentId(apartment.getId())
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusMonths(1).plusDays(7))
                .build();

        mockMvc.perform(post("/api/v1/bookings")
                        .header("Authorization", "Bearer " + renterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk());

        Booking booking = bookingRepository.findAll().stream()
                .filter(b -> b.getRenterId().equals(renter.getId()))
                .findFirst()
                .orElse(null);

        // Step 2: Owner rejects the booking
        BookingApprovalRequest rejectionRequest = BookingApprovalRequest.builder()
                .approved(false)
                .rejectionReason("Dates not available")
                .build();

        mockMvc.perform(post("/api/v1/bookings/" + booking.getId() + "/approve")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rejectionRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("REJECTED"));

        // Verify booking was rejected
        booking = bookingRepository.findById(booking.getId()).orElse(null);
        assertThat(booking).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.OWNER_REJECTED);
        assertThat(booking.getRejectionReason()).isEqualTo("Dates not available");
        assertThat(booking.getRejectedAt()).isNotNull();
    }

    @Test
    public void testUnauthorizedBookingApproval() throws Exception {
        // Create booking
        CreateBookingRequest createRequest = CreateBookingRequest.builder()
                .apartmentId(apartment.getId())
                .startDate(LocalDate.now().plusDays(7))
                .endDate(LocalDate.now().plusMonths(1).plusDays(7))
                .build();

        mockMvc.perform(post("/api/v1/bookings")
                        .header("Authorization", "Bearer " + renterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk());

        Booking booking = bookingRepository.findAll().stream()
                .filter(b -> b.getRenterId().equals(renter.getId()))
                .findFirst()
                .orElse(null);

        // Try to approve as renter (should fail)
        BookingApprovalRequest approvalRequest = BookingApprovalRequest.builder()
                .approved(true)
                .build();

        mockMvc.perform(post("/api/v1/bookings/" + booking.getId() + "/approve")
                        .header("Authorization", "Bearer " + renterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approvalRequest)))
                .andExpect(status().is4xxClientError());
    }
}
