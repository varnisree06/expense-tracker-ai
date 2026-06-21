package com.expensetracker.budget.controller;

import com.expensetracker.budget.dto.*;
import com.expensetracker.budget.service.BudgetService;

import com.expensetracker.common.response.ApiResponse;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ApiResponse<BudgetResponse> create(

            @Valid
            @RequestBody
            CreateBudgetRequest request) {

        return new ApiResponse<>(
                true,
                "Budget created",
                budgetService.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<BudgetResponse>> getAll() {

        return new ApiResponse<>(
                true,
                "Budgets fetched",
                budgetService.getAll()
        );
    }
}