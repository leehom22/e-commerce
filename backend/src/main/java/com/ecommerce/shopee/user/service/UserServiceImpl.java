package com.ecommerce.shopee.user.service;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.user.dto.user.CreateUserRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserAccountRequest;
import com.ecommerce.shopee.user.dto.user.UpdateUserProfileRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.mapper.AddressMapper;
import com.ecommerce.shopee.user.mapper.UserMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.UserProfile;
import com.ecommerce.shopee.user.userProfile.UserProfileRepository;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userProfileRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;
    private final AddressMapper addressMapper;

    public UserServiceImpl(
            UserProfileRepository userProfileRepository,
            UserAccountRepository userAccountRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper,
            AddressMapper addressMapper
    ) {
        this.userProfileRepository = userProfileRepository;
        this.userAccountRepository = userAccountRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.addressMapper = addressMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userAccountRepository.findAllWithProfile().stream().map(userMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        UserAccount userAccount = userAccountRepository.findWithProfileById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        return userMapper.toResponse(userAccount);
    }

    @Override
    public void createUser(CreateUserRequest request) {

        UserAccount userAccount = new UserAccount();

        userAccount.setEmail(request.getEmail());
        userAccount.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        userAccount.setLocked(request.getLocked() != null ? request.getLocked() : false);

        userAccount.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        UserProfile userProfile = userMapper.toProfile(request.getFirstName(), request.getLastName(),
                request.getPhone(), request.getDob(), request.getAvatarUrl());

        // Add address
        if (request.getAddresses() != null) {
            for (var addressRequest : request.getAddresses()) {
                userProfile.addAddress(addressMapper.toAddress(addressRequest));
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
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        userAccountRepository.delete(userAccount);

        return "User with ID " + userId +
                " deleted successfully";
    }

    @Override
    public UserResponse updateUserAccount(
            UpdateUserAccountRequest request,
            Long userId
    ) {

        UserAccount savedUserAccount =
                userAccountRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        if (request.getEmail() != null) {
            savedUserAccount.setEmail(
                    request.getEmail()
            );
        }

        if (request.getPassword() != null) {
            savedUserAccount.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getEnabled() != null) {
            savedUserAccount.setEnabled(
                    request.getEnabled()
            );
        }

        if (Boolean.FALSE.equals(savedUserAccount.getEnabled())) {
            refreshTokenRepository.revokeAllActiveByUserAccountId(savedUserAccount.getId(), LocalDateTime.now());
        }

        if (request.getLocked() != null) {
            savedUserAccount.setLocked(
                    request.getLocked()
            );
        }

        return userMapper.toResponse(userAccountRepository.save(savedUserAccount));
    }

    @Override
    public UserResponse updateUserProfile(
            UpdateUserProfileRequest request,
            Long userId
    ) {

        UserAccount account = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        UserProfile savedUserProfile = account.getUserProfile();
        if (savedUserProfile == null) {
            throw new ResourceNotFoundException("User profile not found");
        }

        if (request.getFirstName() != null) {
            savedUserProfile.setFirstName(
                    request.getFirstName()
            );
        }

        if (request.getLastName() != null) {
            savedUserProfile.setLastName(
                    request.getLastName()
            );
        }

        if (request.getPhone() != null) {
            savedUserProfile.setPhone(
                    request.getPhone()
            );
        }

        if (request.getDob() != null) {
            savedUserProfile.setDob(
                    request.getDob()
            );
        }

        if (request.getAvatarUrl() != null) {
            savedUserProfile.setAvatarUrl(
                    request.getAvatarUrl()
            );
        }

        userProfileRepository.save(savedUserProfile);
        return userMapper.toResponse(account);
    }
}
