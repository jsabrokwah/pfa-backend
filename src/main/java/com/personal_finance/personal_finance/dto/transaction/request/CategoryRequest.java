package com.personal_finance.personal_finance.dto.transaction.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
        @NotBlank(message = "Name is required")
        String name
) {
}

