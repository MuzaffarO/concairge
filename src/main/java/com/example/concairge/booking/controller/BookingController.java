package com.example.concairge.booking.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.booking.dto.*;
import com.example.concairge.booking.service.BookingLifecycleService;
import com.example.concairge.booking.service.BookingService;
import com.example.concairge.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking management endpoints")
public class BookingController {

    private final BookingService bookingService;
    private final BookingLifecycleService lifecycleService;

    @PostMapping
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Create a new booking")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody CreateBookingRequest request
    ) {
        log.info("Create booking request from user: {}", currentUser.getId());
        BookingResponse response = bookingService.createBooking(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get booking details")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Get booking request for ID: {}", id);
        BookingResponse response = bookingService.getBookingById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my/renter")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Get my bookings as renter")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBookingsAsRenter(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Get my bookings as renter for user: {}", currentUser.getId());
        Page<BookingResponse> response = bookingService.getMyBookingsAsRenter(currentUser.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my/owner")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Get my bookings as property owner")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBookingsAsOwner(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Get my bookings as owner for user: {}", currentUser.getId());
        Page<BookingResponse> response = bookingService.getMyBookingsAsOwner(currentUser.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Approve a booking")
    public ResponseEntity<ApiResponse<Void>> approveBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody BookingApprovalRequest request
    ) {
        log.info("Approve booking: {} by owner: {}", id, currentUser.getId());
        lifecycleService.approveBooking(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Booking approved successfully"));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Reject a booking")
    public ResponseEntity<ApiResponse<Void>> rejectBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody BookingRejectionRequest request
    ) {
        log.info("Reject booking: {} by owner: {}", id, currentUser.getId());
        lifecycleService.rejectBooking(id, currentUser.getId(), request.getReason());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Booking rejected"));
    }

    @PostMapping("/{id}/prolong")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Prolong an existing booking")
    public ResponseEntity<ApiResponse<BookingResponse>> prolongBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody ProlongBookingRequest request
    ) {
        log.info("Prolong booking: {} by renter: {}", id, currentUser.getId());
        BookingResponse response = bookingService.prolongBooking(id, currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking prolongation created", response));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Cancel booking: {} by renter: {}", id, currentUser.getId());
        bookingService.cancelBooking(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Booking cancelled successfully"));
    }
}
