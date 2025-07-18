package com.personal_finance.personal_finance.service;

import com.personal_finance.personal_finance.dto.UserResponse;
import com.personal_finance.personal_finance.dto.request.UserUpdateRequest;
import com.personal_finance.personal_finance.entity.User;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

public interface UserService {
    User getUser(Long userId);
    UserResponse getUserById(Long userId);
    User getUserByEmail(String email);
    List<UserResponse> getAllUsers();
    UserResponse updateUserProfile(Long userId, UserUpdateRequest updateRequest);
    void changePassword(Long userId, String oldPassword, String newPassword);
    void deleteUser(Long userId);
    void updateBalance(Long userId, BigDecimal amountChange);

    public UserResponse updateProfileImage(Long userId, MultipartFile file) throws IOException;
    }