package com.personal_finance.personal_finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data; // The actual response data (e.g., AuthResponse, Transaction, List<Budget>)

    // Constructor for cases where there's no specific data payload (e.g., successful registration)
    public ApiResponse(boolean success, String message) {
        this(success, message, null);
    }
}
