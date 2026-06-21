package com.expensetracker.receipt.dto;

import com.expensetracker.expense.dto.ExpenseResponse;

public record ReceiptExpenseResponse(
        String extractedText,
        ExpenseResponse expense
) {
}