package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.UserResponse;
import com.personal_finance.personal_finance.dto.request.UserUpdateRequest;
import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.exception.DuplicateEmailException;
import com.personal_finance.personal_finance.exception.PasswordMismatchException;
import com.personal_finance.personal_finance.exception.ResourceNotFoundException;
import com.personal_finance.personal_finance.mapper.UserMapper;
import com.personal_finance.personal_finance.repository.RefreshTokenRepository;
import com.personal_finance.personal_finance.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final S3Service s3Service;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepository, S3Service s3Service) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.s3Service = s3Service;
    }
    public User getUser(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    public UserResponse getUserById(Long userId) {
        User foundUser = getUser(userId);
        return userMapper.toDTO(foundUser);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(userMapper::toDTO).collect(Collectors.toList());
    }


    public UserResponse updateProfileImage(Long userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Delete old image if exists
        if (user.getProfileImageUrl() != null) {
            s3Service.deleteFile(user.getProfileImageUrl());
        }

        // Upload new image
        String imageUrl = s3Service.uploadFile(file);
        user.setProfileImageUrl(imageUrl);
        userRepository.save(user);

        return userMapper.toDTO(user);
    }

    public UserResponse updateUserProfile(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setFullName(request.fullName());
        user.setEmail(request.email());

        // Only update image if URL is provided
        if (request.profileImageUrl() != null) {
            user.setProfileImageUrl(request.profileImageUrl());
        }

        userRepository.save(user);
        return userMapper.toDTO(user);
    }


    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUser(userId);

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new PasswordMismatchException("Old password does not match.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        log.info("Password for user ID {} changed successfully.", userId);
    }


    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        User user = getUser(userId);
        refreshTokenRepository.deleteByUser(user);
        userRepository.deleteById(userId);
        log.info("User with ID {} deleted successfully.", userId);
    }

    @Transactional
    public void updateBalance(Long userId, BigDecimal amountChange) {
        User user = getUser(userId);
        user.setCurrentBalance(user.getCurrentBalance().add(amountChange));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
}