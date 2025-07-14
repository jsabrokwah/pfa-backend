package com.personal_finance.personal_finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    // Potentially user details if needed on login (e.g., username, user ID)
     private Long userId;
     private String username;
}