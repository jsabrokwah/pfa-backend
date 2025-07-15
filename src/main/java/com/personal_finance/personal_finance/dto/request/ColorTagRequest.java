package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ColorTagRequest(
        @NotBlank(message = "Hex code is required")
        @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "Hex code must be a valid 6-digit hex color (e.g., #FF5733)")
        String hexCode,

        @NotBlank(message = "Label is required")
        @Size(min = 2, max = 50, message = "Label must be between 2 and 50 characters")
        String label
) {

}
