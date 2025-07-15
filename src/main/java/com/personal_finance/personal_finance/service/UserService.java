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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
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

    @Transactional
    public UserResponse updateUserProfile(Long userId, UserUpdateRequest updateRequest) {
        User userToUpdate = getUser(userId);
        if (!userToUpdate.getEmail().equals(updateRequest.email().toLowerCase()) && userRepository.existsByEmail(updateRequest.email().toLowerCase())) {
            throw new DuplicateEmailException("Email already taken: " + updateRequest.email());
        }

        String[] fullName = updateRequest.fullName().split(" ");
        if (fullName[0] != null) userToUpdate.setFirstName(fullName[0]);
        if (fullName[1] != null) userToUpdate.setLastName(fullName[1]);
        if (updateRequest.email() != null) userToUpdate.setEmail(updateRequest.email().toLowerCase());
        userToUpdate.setUpdatedAt(LocalDateTime.now());

        User savedUser =  userRepository.save(userToUpdate);

        return userMapper.toDTO(savedUser);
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
        refreshTokenRepository.deleteByUser(user); // Assuming you have a method like this in your RefreshTokenRepository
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