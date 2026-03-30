package com.example.concairge.admin.controller;

import com.example.concairge.admin.dto.AuditResponse;
import com.example.concairge.admin.dto.ErrorListResponse;
import com.example.concairge.admin.dto.HealthOverviewResponse;
import com.example.concairge.admin.service.AdminService;
import com.example.concairge.common.api.ApiResponse;
import com.example.concairge.common.constants.Constants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_V1 + "/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin management APIs")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/health/overview")
    @Operation(summary = "Get system health overview")
    public ApiResponse<HealthOverviewResponse> getHealthOverview() {
        HealthOverviewResponse response = adminService.getHealthOverview();
        return ApiResponse.success(response);
    }

    @GetMapping("/errors")
    @Operation(summary = "Get system errors")
    public ApiResponse<ErrorListResponse> getErrors() {
        ErrorListResponse response = adminService.getErrors();
        return ApiResponse.success(response);
    }

    @GetMapping("/audit")
    @Operation(summary = "Get audit logs")
    public ApiResponse<AuditResponse> getAuditLogs(
            @RequestParam(defaultValue = "100") int limit) {
        AuditResponse response = adminService.getAuditLogs(limit);
        return ApiResponse.success(response);
    }
}
