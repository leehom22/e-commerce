package com.ecommerce.shopee.user.service;

import java.util.List;

import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserAccountRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserProfileRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;

public interface UserService {

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long userId);

    void createUser(CreateUserRequest request);

    String deleteUser(Long userId);

    UserResponse updateUserAccount(
            UpdateUserAccountRequest request,
            Long userId
    );

    UserResponse updateUserProfile(
            UpdateUserProfileRequest request,
            Long userId
    );
}
