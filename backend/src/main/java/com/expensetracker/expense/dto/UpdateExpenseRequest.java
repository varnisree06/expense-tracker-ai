package com.expensetracker.expense.dto;

import com.expensetracker.expense.entity.PaymentMethod;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateExpenseRequest(

        @NotNull
        @Positive
        BigDecimal amount,

        @NotBlank
        String description,

        String merchant,

        @NotNull
        LocalDate expenseDate,

        @NotNull
        PaymentMethod paymentMethod,

        @NotNull
        UUID categoryId

) {
}