package com.expensetracker.dashboard.controller;

import com.expensetracker.common.response.ApiResponse;

import com.expensetracker.dashboard.dto.DashboardResponse;
import com.expensetracker.dashboard.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardResponse> getDashboard() {

        return new ApiResponse<>(
                true,
                "Dashboard fetched",
                dashboardService.getDashboard()
        );
    }
}