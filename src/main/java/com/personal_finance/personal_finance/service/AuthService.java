package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.AdminRegistrationRequest;
import com.personal_finance.personal_finance.dto.request.UserRegistrationRequest;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.enums.UserRole;
import com.personal_finance.personal_finance.repository.UserRepository;
import com.personal_finance.personal_finance.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Slf4j
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager, JwtUtils jwtUtils, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }


    @Transactional
    public AuthResponse registerNewUser(UserRegistrationRequest registrationRequest) {
        if (!registrationRequest.password().equals(registrationRequest.passwordConfirmation())) {
            throw new RuntimeException("Passwords do not match");
        }

        if (userRepository.existsByEmail(registrationRequest.email())) {
            throw new RuntimeException("Email already registered: " + registrationRequest.email());
        }

        User newUser = User.builder()
                .firstName(registrationRequest.firstName())
                .lastName(registrationRequest.lastName())
                .email(registrationRequest.email())
                .password(passwordEncoder.encode(registrationRequest.password()))
                .role(UserRole.USER)
                .currentBalance(java.math.BigDecimal.ZERO) // Initialize balance
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(newUser);

        String accessToken = jwtUtils.generateAccessToken(savedUser.getEmail());

        return new AuthResponse(accessToken, null, savedUser.getId(), savedUser.getEmail());
    }

    @Transactional
    public AuthResponse registerNewAdmin(AdminRegistrationRequest registrationRequest) {
        if (!registrationRequest.password().equals(registrationRequest.passwordConfirmation())) {
            throw new RuntimeException("Passwords do not match");
        }

        if (userRepository.existsByEmail(registrationRequest.email())) {
            throw new RuntimeException("Email already registered: " + registrationRequest.email());
        }

        User newAdmin = User.builder()
                .firstName(registrationRequest.email())
                .lastName(registrationRequest.lastName())
                .email(registrationRequest.email())
                .password(passwordEncoder.encode(registrationRequest.password()))
                .role(UserRole.ADMIN)
                .currentBalance(java.math.BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedAdmin = userRepository.save(newAdmin);

        String accessToken = jwtUtils.generateAccessToken(savedAdmin.getEmail());
        String refreshTokenString = jwtUtils.generateRefreshToken(savedAdmin.getEmail());

        return new AuthResponse(accessToken, refreshTokenString, savedAdmin.getId(), savedAdmin.getEmail());
    }
}