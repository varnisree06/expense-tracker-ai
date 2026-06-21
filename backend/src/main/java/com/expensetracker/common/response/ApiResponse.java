package com.expensetracker.common.response;

public record ApiResponse<T>(

        boolean success,
        String message,
        T data

) {
}