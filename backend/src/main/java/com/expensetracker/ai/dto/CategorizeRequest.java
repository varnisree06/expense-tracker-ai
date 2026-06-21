package com.expensetracker.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record CategorizeRequest(

        @NotBlank
        String description

) {
}