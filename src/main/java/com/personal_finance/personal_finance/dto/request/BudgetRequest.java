package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record BudgetRequest (
        @NotNull(message = "Category ID is required")
        Long categoryId,

        @NotNull(message = "Max spending is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Max spending must be greater than 0")
        Double maxSpending,

        @NotNull(message = "Color tag ID is required")
        Long colorTagId
){
}
