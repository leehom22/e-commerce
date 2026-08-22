package com.ecommerce.shopee.user.service;

import java.util.List;

import com.ecommerce.shopee.user.userAccount.model.UserAccount;
import com.ecommerce.shopee.user.userProfile.model.UserProfile;

public interface UserService {

    List<UserAccount> getAllUsers();

    void createUser(UserAccount userAccount);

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