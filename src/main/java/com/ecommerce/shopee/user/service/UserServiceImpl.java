package com.ecommerce.shopee.user.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.ecommerce.shopee.user.userProfile.UserProfileRepository;

@Service
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserProfileRepository userRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder =passwordEncoder;
    }

    @Override
    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    @Override
    public UserResponse getUserById(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserResponse response = new UserResponse();

        response.setId(userAccount.getId());
        response.setEmail(userAccount.getEmail());
        response.setEnabled(userAccount.getEnabled());
        response.setLocked(userAccount.getLocked());
        response.setCreatedAt(userAccount.getCreatedAt());
        response.setUpdatedAt(userAccount.getUpdatedAt());

        UserProfile userProfile = userAccount.getUserProfile();

        if(userProfile != null){
                response.setFirstName(userProfile.getFirstName());
                response.setLastName(userProfile.getLastName());
                response.setPhone(userProfile.getPhone());
                response.setDob(userProfile.getDob());
                response.setAvatarUrl(userProfile.getAvatarUrl());

                response.setAddresses(userProfile.getAddresses());
        }

        return response;
    }

    @Override
    public void createUser(CreateUserRequest request) {

        UserAccount userAccount = new UserAccount();

        userAccount.setEmail(request.getEmail());
        userAccount.setEnabled(request.getEnabled());
        userAccount.setLocked(request.getLocked());

        String encodePassword = 
                passwordEncoder.encode(request.getPassword());

        userAccount.setPasswordHash(encodePassword);

        UserProfile userProfile = new UserProfile();

        userProfile.setFirstName(request.getFirstName());
        userProfile.setLastName(request.getLastName());
        userProfile.setPhone(request.getPhone());
        userProfile.setDob(request.getDob());
        userProfile.setAvatarUrl(request.getAvatarUrl());

        // Add address
        if (request.getAddresses() != null) {
                for (Address address : request.getAddresses()) {
                userProfile.addAddress(address);
                }
        }

        // Connect UserAccount <-> UserProfile
        userProfile.setUserAccount(userAccount);
        userAccount.setUserProfile(userProfile);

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