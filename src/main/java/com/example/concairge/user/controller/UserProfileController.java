package com.example.concairge.user.controller;

import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.user.dto.UpdateUserProfileRequest;
import com.example.concairge.user.dto.UserProfileResponse;
import com.example.concairge.user.dto.UserSummaryResponse;
import com.example.concairge.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "User profile management endpoints")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Get profile request for user: {}", currentUser.getId());
        UserProfileResponse response = userProfileService.getMyProfile(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update my profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        log.info("Update profile request for user: {}", currentUser.getId());
        UserProfileResponse response = userProfileService.updateMyProfile(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @DeleteMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete my profile")
    public ResponseEntity<ApiResponse<Void>> deleteMyProfile(
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        log.info("Delete profile request for user: {}", currentUser.getId());
        userProfileService.deleteMyProfile(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.successWithMessage("Profile deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user summary by ID")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getUserSummary(@PathVariable Long id) {
        log.info("Get user summary request for user: {}", id);
        UserSummaryResponse response = userProfileService.getUserSummary(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
