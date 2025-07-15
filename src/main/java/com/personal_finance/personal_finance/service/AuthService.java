package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.AuthResponse;
import com.personal_finance.personal_finance.dto.request.AdminRegistrationRequest;
import com.personal_finance.personal_finance.dto.request.UserLoginRequest;
import com.personal_finance.personal_finance.dto.request.UserRegistrationRequest;
import com.personal_finance.personal_finance.entity.PasswordResetToken;
import com.personal_finance.personal_finance.entity.RefreshToken;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.enums.UserRole;
import com.personal_finance.personal_finance.exception.DuplicateEmailException;
import com.personal_finance.personal_finance.exception.InvalidRefreshTokenException;
import com.personal_finance.personal_finance.exception.PasswordMismatchException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.repository.PasswordResetTokenRepository;
import com.personal_finance.personal_finance.repository.RefreshTokenRepository;
import com.personal_finance.personal_finance.repository.UserRepository;
import com.personal_finance.personal_finance.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;


@Slf4j
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;

    public AuthService(AuthenticationManager authenticationManager, JwtUtils jwtUtils, PasswordEncoder passwordEncoder, UserRepository userRepository, RefreshTokenRepository refreshTokenRepository, PasswordResetTokenRepository passwordResetTokenRepository, EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailService = emailService;
    }


    @Transactional
    public AuthResponse registerNewUser(UserRegistrationRequest registrationRequest) {
        if (!registrationRequest.password().equals(registrationRequest.passwordConfirmation())) {
            throw new PasswordMismatchException("Passwords do not match");
        }

        if (userRepository.existsByEmail(registrationRequest.email().toLowerCase())) {
            throw new DuplicateEmailException("Email already registered: " + registrationRequest.email().toLowerCase());
        }

        String[] fullName = registrationRequest.fullName().split(" ");

        User newUser = User.builder()
                .firstName(fullName[0])
                .lastName(fullName[1])
                .email(registrationRequest.email().toLowerCase())
                .password(passwordEncoder.encode(registrationRequest.password()))
                .role(UserRole.USER)
                .currentBalance(java.math.BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(newUser);

        String accessToken = jwtUtils.generateAccessToken(savedUser.getEmail());
        String refreshToken = jwtUtils.generateRefreshToken(savedUser.getEmail());

        RefreshToken newRefreshToken = RefreshToken.builder()
                .token(refreshToken)
                .user(savedUser)
                .expiryDate(jwtUtils.extractAllClaims(refreshToken).getExpiration().toInstant())
                .build();
        refreshTokenRepository.save(newRefreshToken);

        return new AuthResponse(accessToken, refreshToken, savedUser.getId(), savedUser.getEmail());
    }

    @Transactional
    public AuthResponse registerNewAdmin(AdminRegistrationRequest registrationRequest) {
        if (!registrationRequest.password().equals(registrationRequest.passwordConfirmation())) {
            throw new PasswordMismatchException("Passwords do not match");
        }

        if (userRepository.existsByEmail(registrationRequest.email())) {
            throw new DuplicateEmailException("Email already registered: " + registrationRequest.email());
        }

        String[] fullName = registrationRequest.fullName().split(" ");


        User newAdmin = User.builder()
                .firstName(fullName[0])
                .lastName(fullName[1])
                .email(registrationRequest.email().toLowerCase())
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

    @Transactional
    public AuthResponse loginUser(UserLoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.email().toLowerCase(), loginRequest.password())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User user = userRepository.findByEmail(loginRequest.email().toLowerCase())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + loginRequest.email()));


            String accessToken = jwtUtils.generateAccessToken(user.getEmail());
            String refreshTokenString = jwtUtils.generateRefreshToken(user.getEmail());

            Optional<RefreshToken> existingRefreshToken = refreshTokenRepository.findByUser(user);
            RefreshToken savedRefreshToken;
            if (existingRefreshToken.isPresent()) {
                savedRefreshToken = existingRefreshToken.get();
                savedRefreshToken.setToken(refreshTokenString);
                savedRefreshToken.setExpiryDate(jwtUtils.extractAllClaims(refreshTokenString).getExpiration().toInstant());
                savedRefreshToken.setRevoked(false);
            } else {
                savedRefreshToken = RefreshToken.builder()
                        .token(refreshTokenString)
                        .user(user)
                        .expiryDate(jwtUtils.extractAllClaims(refreshTokenString).getExpiration().toInstant())
                        .build();
            }
            refreshTokenRepository.save(savedRefreshToken);


            return new AuthResponse(accessToken, refreshTokenString, user.getId(), user.getEmail());
        } catch (AuthenticationException e) {
            throw e;
        }
    }

    @Transactional
    public void logoutUser(String token, String refreshTokenValue) {
        if (refreshTokenValue != null && !refreshTokenValue.isEmpty()) {
            refreshTokenRepository.findByToken(refreshTokenValue).ifPresent(refreshToken -> {
                refreshToken.setRevoked(true);
                refreshTokenRepository.save(refreshToken);
                log.info("Refresh token revoked for user: {}", refreshToken.getUser().getEmail());
            });
        }

        if (token != null && !token.isEmpty()) {
            jwtUtils.blacklistToken(token);
            log.info("User logout initiated. Token blacklisted: {}", token);
        } else {
            log.warn("Logout initiated without a token provided in the Authorization header.");
        }
        log.info("User logout initiated. Refresh token (if provided) was revoked.");
    }

    @Transactional
    public AuthResponse refreshAccessToken(String refreshTokenString) {
        return refreshTokenRepository.findByToken(refreshTokenString)
                .map(refreshToken -> {
                    if (refreshToken.getRevoked() || refreshToken.getExpiryDate().isBefore(Instant.now())) {
                        throw new InvalidRefreshTokenException("Refresh token is expired or revoked.");
                    }
                    String username = jwtUtils.extractUsername(refreshTokenString);
                    User user = userRepository.findByEmail(username)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found from refresh token: " + username));

                    // Generate a new access token
                    String newAccessToken = jwtUtils.generateAccessToken(user.getEmail());

                    // OPTIONAL: Implement Refresh Token Rotation (generate a new refresh token and invalidate the old one)
                    // This enhances security by making refresh tokens single-use.
                    // For now, we'll just return a new access token.
                    // If you want rotation, uncomment and adjust the following:
                    // refreshToken.setRevoked(true); // Invalidate old refresh token
                    // refreshTokenRepository.save(refreshToken);
                    // String newRefreshTokenString = jwtService.generateRefreshToken(user.getEmail());
                    // RefreshToken newRefreshToken = RefreshToken.builder()
                    //        .token(newRefreshTokenString)
                    //        .user(user)
                    //        .expiryDate(jwtService.extractAllClaims(newRefreshTokenString).getExpiration().toInstant())
                    //        .build();
                    // refreshTokenRepository.save(newRefreshToken);
                    // return new AuthResponse(newAccessToken, newRefreshTokenString, user.getId(), user.getEmail());


                    return new AuthResponse(newAccessToken, refreshTokenString, user.getId(), user.getEmail()); // Return new access token with existing refresh token
                })
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found."));
    }

    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        Optional<PasswordResetToken> existingTokenOptional = passwordResetTokenRepository.findByUser(user);

        if (existingTokenOptional.isPresent()) {
            PasswordResetToken existingToken = existingTokenOptional.get();

            LocalDateTime tokenIssuedAt = existingToken.getExpiryDate().minusMinutes(15);
            if (tokenIssuedAt.isAfter(LocalDateTime.now().minusMinutes(1))) {
                log.warn("Password reset already requested recently for user: {}. Please wait before requesting again.", email);
                return;
            }
            // If the existing token is old enough or simply present, delete it to ensure uniqueness
            passwordResetTokenRepository.delete(existingToken);
            log.info("Existing password reset token for user {} deleted.", email);
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(15);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(expiryDate)
                .build();

        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), token);
        log.info("Password reset email sent to {}", user.getEmail());
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmNewPassword) {
        if (!newPassword.equals(confirmNewPassword)) {
            throw new PasswordMismatchException("New password and confirmation do not match.");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or expired password reset token."));

        if (resetToken.isExpired()) {
            // Clean up expired token
            passwordResetTokenRepository.delete(resetToken);
            throw new ResourceNotFoundException("Password reset token has expired.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Invalidate the token after successful password reset
        passwordResetTokenRepository.delete(resetToken);
        log.info("Password successfully reset for user: {}", user.getEmail());
    }
}