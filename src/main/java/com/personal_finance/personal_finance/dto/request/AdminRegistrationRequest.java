package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminRegistrationRequest(
        @NotBlank(message = "Full name is required")
        @Pattern(
                regexp = "^[a-zA-Z]+\\s[a-zA-Z]+$",
                message = "Full name must be exactly 2 words (e.g., 'John Doe')"
        )
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters long")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).*$",
                message = "Password must contain at least one uppercase letter, one number, and one special character (!@#$%^&*()_+-=[]{};':\"\\|,.<>/?).")
        String password,

        @NotBlank(message = "Password confirmation is required")
        String passwordConfirmation
) {}