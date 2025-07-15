package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.*;


public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        @Size(min = 2, max = 50, message = "Category name must be between 2 and 50 characters")
        String name
) {
}
