package com.ecommerce.shopee.user.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.shopee.user.userAccount.model.UserAccount;
import com.ecommerce.shopee.user.userAccount.repository.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.model.UserProfile;
import com.ecommerce.shopee.user.userProfile.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;

    public UserServiceImpl(
            UserRepository userRepository,
            UserAccountRepository userAccountRepository
    ) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    @Override
    public void createUser(UserAccount userAccount) {

        if (userAccount.getUserProfile() != null) {
            userAccount.getUserProfile()
                    .setUserAccount(userAccount);
        }

        userAccountRepository.save(userAccount);
    }

    @Override
    public String deleteUser(Long userId) {

        UserAccount userAccount = userAccountRepository
                .findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User account not found"
                        )
                );

        userAccountRepository.delete(userAccount);

        return "User with ID " + userId +
                " deleted successfully";
    }

    @Override
    public UserAccount updateUserAccount(
            UserAccount userAccount,
            Long userId
    ) {

        UserAccount savedUserAccount =
                userAccountRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User account not found"
                                )
                        );

        if (userAccount.getEmail() != null) {
            savedUserAccount.setEmail(
                    userAccount.getEmail()
            );
        }

        if (userAccount.getPasswordHash() != null) {
            savedUserAccount.setPasswordHash(
                    userAccount.getPasswordHash()
            );
        }

        if (userAccount.getEnabled() != null) {
            savedUserAccount.setEnabled(
                    userAccount.getEnabled()
            );
        }

        if (userAccount.getLocked() != null) {
            savedUserAccount.setLocked(
                    userAccount.getLocked()
            );
        }

        return userAccountRepository.save(
                savedUserAccount
        );
    }

    @Override
    public UserProfile updateUserProfile(
            UserProfile userProfile,
            Long userProfileId
    ) {

        UserProfile savedUserProfile =
                userRepository.findById(userProfileId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "User profile not found"
                                )
                        );

        if (userProfile.getFirstName() != null) {
            savedUserProfile.setFirstName(
                    userProfile.getFirstName()
            );
        }

        if (userProfile.getLastName() != null) {
            savedUserProfile.setLastName(
                    userProfile.getLastName()
            );
        }

        if (userProfile.getPhone() != null) {
            savedUserProfile.setPhone(
                    userProfile.getPhone()
            );
        }

        if (userProfile.getDob() != null) {
            savedUserProfile.setDob(
                    userProfile.getDob()
            );
        }

        if (userProfile.getAvatarUrl() != null) {
            savedUserProfile.setAvatarUrl(
                    userProfile.getAvatarUrl()
            );
        }

        return userRepository.save(savedUserProfile);
    }
}