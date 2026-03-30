package com.example.concairge.admin.controller;

import com.example.concairge.admin.dto.DashboardOwnerResponse;
import com.example.concairge.admin.dto.DashboardRenterResponse;
import com.example.concairge.admin.service.DashboardService;
import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_V1 + "/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "User dashboard APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/renter")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Get renter dashboard")
    public ApiResponse<DashboardRenterResponse> getRenterDashboard(
            @AuthenticationPrincipal SecurityUser currentUser) {
        DashboardRenterResponse response = dashboardService.getRenterDashboard(currentUser.getId());
        return ApiResponse.success(response);
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @Operation(summary = "Get property owner dashboard")
    public ApiResponse<DashboardOwnerResponse> getOwnerDashboard(
            @AuthenticationPrincipal SecurityUser currentUser) {
        DashboardOwnerResponse response = dashboardService.getOwnerDashboard(currentUser.getId());
        return ApiResponse.success(response);
    }
}
