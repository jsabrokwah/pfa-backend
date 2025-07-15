package com.personal_finance.personal_finance.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "Refresh token is required for logout.")
        String refreshToken
) {}