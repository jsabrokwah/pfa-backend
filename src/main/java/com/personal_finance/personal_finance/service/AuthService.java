package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.AdminRegistrationRequest;
import com.personal_finance.personal_finance.dto.request.UserLoginRequest;
import com.personal_finance.personal_finance.dto.request.UserRegistrationRequest;
import org.springframework.transaction.annotation.Transactional;

public interface AuthService {
    @Transactional
    AuthResponse registerNewUser(UserRegistrationRequest registrationRequest);

    @Transactional
    AuthResponse registerNewAdmin(AdminRegistrationRequest registrationRequest);

    @Transactional
    AuthResponse loginUser(UserLoginRequest loginRequest);

    @Transactional
    void logoutUser(String token, String refreshTokenValue);

    @Transactional
    AuthResponse refreshAccessToken(String refreshTokenString);

    @Transactional
    void requestPasswordReset(String email);

    @Transactional
    void resetPassword(String token, String newPassword, String confirmNewPassword);
}