package com.ecommerce.shopee.user.service;

import java.util.List;

import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userProfile.UserProfile;

public interface UserService {

    List<UserAccount> getAllUsers();

    UserResponse getUserById(Long userId);

    void createUser(CreateUserRequest request);

    String deleteUser(Long userId);

    UserAccount updateUserAccount(
            UserAccount userAccount,
            Long userId
    );

    UserProfile updateUserProfile(
            UserProfile userProfile,
            Long userProfileId
    );
}