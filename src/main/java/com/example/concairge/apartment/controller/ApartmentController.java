package com.example.concairge.apartment.controller;

import com.example.concairge.apartment.dto.*;
import com.example.concairge.apartment.service.ApartmentSearchService;
import com.example.concairge.apartment.service.ApartmentService;
import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.ApartmentStatus;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/apartments")
@RequiredArgsConstructor
@Tag(name = "Apartments", description = "Apartment management endpoints")
public class ApartmentController {

    private final ApartmentService apartmentService;
    private final ApartmentSearchService searchService;

    @PostMapping
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Create a new apartment listing")
    public ResponseEntity<ApiResponse<ApartmentDetailResponse>> createApartment(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody CreateApartmentRequest request
    ) {
        log.info("Create apartment request from user: {}", currentUser.getId());
        ApartmentDetailResponse response = apartmentService.createApartment(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Apartment created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Update an apartment listing")
    public ResponseEntity<ApiResponse<ApartmentDetailResponse>> updateApartment(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody UpdateApartmentRequest request
    ) {
        log.info("Update apartment request for ID: {}", id);
        ApartmentDetailResponse response = apartmentService.updateApartment(id, currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Apartment updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Delete an apartment listing")
    public ResponseEntity<ApiResponse<Void>> deleteApartment(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Delete apartment request for ID: {}", id);
        apartmentService.deleteApartment(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Apartment deleted successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get apartment details by ID")
    public ResponseEntity<ApiResponse<ApartmentDetailResponse>> getApartmentById(@PathVariable Long id) {
        log.info("Get apartment request for ID: {}", id);
        ApartmentDetailResponse response = apartmentService.getApartmentByIdAndIncrementView(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all available apartments")
    public ResponseEntity<ApiResponse<Page<ApartmentListItemResponse>>> getAvailableApartments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        log.info("Get available apartments request");
        Page<ApartmentListItemResponse> response = apartmentService.getAvailableApartments(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Get my apartment listings")
    public ResponseEntity<ApiResponse<Page<ApartmentListItemResponse>>> getMyApartments(
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Get my apartments request for user: {}", currentUser.getId());
        Page<ApartmentListItemResponse> response = apartmentService.getMyApartments(currentUser.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/search")
    @Operation(summary = "Search apartments with filters")
    public ResponseEntity<ApiResponse<Page<ApartmentListItemResponse>>> searchApartments(
            @Valid @RequestBody ApartmentSearchRequest request
    ) {
        log.info("Search apartments request");
        Page<ApartmentListItemResponse> response = searchService.searchApartments(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Update apartment status")
    public ResponseEntity<ApiResponse<ApartmentDetailResponse>> updateStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @RequestParam ApartmentStatus status
    ) {
        log.info("Update status for apartment: {} to {}", id, status);
        ApartmentDetailResponse response = apartmentService.updateApartmentStatus(id, currentUser.getId(), status);
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", response));
    }

    @PostMapping("/{id}/alerts")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Add alert to apartment")
    public ResponseEntity<ApiResponse<ApartmentAlertResponse>> addAlert(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody ApartmentAlertRequest request
    ) {
        log.info("Add alert to apartment: {}", id);
        ApartmentAlertResponse response = apartmentService.addAlert(id, currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Alert added successfully", response));
    }

    @PatchMapping("/{id}/alerts/{alertId}/resolve")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Resolve an apartment alert")
    public ResponseEntity<ApiResponse<Void>> resolveAlert(
            @PathVariable Long id,
            @PathVariable Long alertId,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Resolve alert: {} for apartment: {}", alertId, id);
        apartmentService.resolveAlert(id, alertId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Alert resolved successfully"));
    }

    @GetMapping("/{id}/alerts")
    @Operation(summary = "Get active alerts for an apartment")
    public ResponseEntity<ApiResponse<List<ApartmentAlertResponse>>> getActiveAlerts(@PathVariable Long id) {
        log.info("Get alerts for apartment: {}", id);
        List<ApartmentAlertResponse> response = apartmentService.getActiveAlerts(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
