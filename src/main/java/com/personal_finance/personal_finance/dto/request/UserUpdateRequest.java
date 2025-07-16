package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(
//        @NotBlank(message = "First name is required")
//        String firstName,
//
//        @NotBlank(message = "Last name is required")
//        String lastName,

        @NotBlank(message = "Full name is required")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email
) {}