package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.AdminRegistrationRequest;
import com.personal_finance.personal_finance.dto.request.UserLoginRequest;
import com.personal_finance.personal_finance.dto.request.UserRegistrationRequest;
import org.springframework.transaction.annotation.Transactional;

public interface AuthService {
    AuthResponse registerNewUser(UserRegistrationRequest registrationRequest);

    AuthResponse registerNewAdmin(AdminRegistrationRequest registrationRequest);

    AuthResponse loginUser(UserLoginRequest loginRequest);

    void logoutUser(String token, String refreshTokenValue);

    AuthResponse refreshAccessToken(String refreshTokenString);

    void requestPasswordReset(String email);

    void resetPassword(String token, String newPassword, String confirmNewPassword);
}