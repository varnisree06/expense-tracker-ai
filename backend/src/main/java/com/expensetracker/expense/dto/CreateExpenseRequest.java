package com.expensetracker.expense.dto;

import com.expensetracker.expense.entity.PaymentMethod;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateExpenseRequest(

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

        UUID categoryId

) {
}