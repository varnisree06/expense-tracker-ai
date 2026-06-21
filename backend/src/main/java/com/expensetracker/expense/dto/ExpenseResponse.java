package com.expensetracker.expense.dto;

import com.expensetracker.expense.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(

        UUID id,

        BigDecimal amount,

        String description,

        String merchant,

        LocalDate expenseDate,

        PaymentMethod paymentMethod,

        UUID categoryId,

        String categoryName

) {
}