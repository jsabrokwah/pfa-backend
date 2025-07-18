package com.personal_finance.personal_finance.controller;

import com.personal_finance.personal_finance.dto.ApiResponse;
import com.personal_finance.personal_finance.dto.DashboardResponse;
import com.personal_finance.personal_finance.service.general.GeneralApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Dashboard View", description = "Operations related to dashboard data retrieval")
public class GeneralController {

    private final GeneralApplicationService applicationService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        DashboardResponse dashboardResponse = applicationService.getDashboardData();
        return ResponseEntity.ok( new ApiResponse<>(true, "Dashboard data retrieved successfully", dashboardResponse));
    }
}
