package com.expensetracker.expense.controller;

import com.expensetracker.common.response.ApiResponse;
import com.expensetracker.expense.dto.*;


import com.expensetracker.expense.entity.PaymentMethod;
import com.expensetracker.expense.service.ExpenseService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ApiResponse<ExpenseResponse> create(
            @Valid
            @RequestBody
            CreateExpenseRequest request) {

        return new ApiResponse<>(
                true,
                "Expense created",
                expenseService.create(request)
        );
    }

    @GetMapping
    public ApiResponse<List<ExpenseResponse>> getAll() {

        return new ApiResponse<>(
                true,
                "Expenses fetched",
                expenseService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<ExpenseResponse> getById(
            @PathVariable UUID id) {

        return new ApiResponse<>(
                true,
                "Expense fetched",
                expenseService.getById(id)
        );
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable UUID id) {

        expenseService.delete(id);

        return new ApiResponse<>(
                true,
                "Expense deleted",
                null
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<ExpenseResponse> update(

            @PathVariable UUID id,

            @Valid
            @RequestBody
            UpdateExpenseRequest request) {

        return new ApiResponse<>(
                true,
                "Expense updated",
                expenseService.update(id, request)
        );
    }

    @GetMapping("/page")
    public ApiResponse<ExpensePageResponse> getExpenses(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "expenseDate")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String sortDir,

            @RequestParam(required = false)
            PaymentMethod paymentMethod,

            @RequestParam(required = false)
            LocalDate startDate,

            @RequestParam(required = false)
            LocalDate endDate

    ) {

        return new ApiResponse<>(
                true,
                "Expenses fetched",
                expenseService.getExpenses(
                        page,
                        size,
                        sortBy,
                        sortDir,
                        paymentMethod,
                        startDate,
                        endDate)
        );
    }
}