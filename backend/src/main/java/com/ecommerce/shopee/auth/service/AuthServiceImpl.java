package com.ecommerce.shopee.auth.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.dto.LoginRequest;
import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.dto.RegisterRequest;
import com.ecommerce.shopee.auth.exception.runtimeException.AccountDisabledException;
import com.ecommerce.shopee.auth.exception.runtimeException.EmailAlreadyRegisteredException;
import com.ecommerce.shopee.auth.exception.runtimeException.ExpiredRefreshTokenException;
import com.ecommerce.shopee.auth.exception.runtimeException.InvalidCredentialsException;
import com.ecommerce.shopee.auth.exception.runtimeException.InvalidRefreshTokenException;
import com.ecommerce.shopee.auth.exception.runtimeException.RefreshTokenReuseException;
import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.auth.role.Role;
import com.ecommerce.shopee.auth.role.RoleRepository;
import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRole;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.user.mapper.UserMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.UserProfile;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;
    private final AuthTokenService authTokenService;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        // Check whether email already exists
        if (userAccountRepository
                .findByEmail(request.getEmail())
                .isPresent()) {
            throw new EmailAlreadyRegisteredException(
                    "Email already registered");
        }

        // Create UserAccount
        UserAccount userAccount = new UserAccount();

        userAccount.setEmail(request.getEmail());

        userAccount.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        userAccount.setEnabled(true);
        userAccount.setLocked(false);

        // Create UserProfile
        UserProfile userProfile = userMapper.toProfile(request.getFirstName(), request.getLastName(),
                request.getPhone(), request.getDob(), request.getAvatarUrl());

        // Connect both sides
        userProfile.setUserAccount(userAccount);

        userAccount.setUserProfile(userProfile);

        // Save account + profile
        userAccountRepository.save(userAccount);

        // Assign default CUSTOMER role
        Role userRole = roleRepository
                .findByName(RoleType.CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("CUSTOMER role not found"));

        UserRole userRoleMapping = new UserRole();

        userRoleMapping.setUserAccount(userAccount);
        userRoleMapping.setRole(userRole);
        userRoleRepository.save(userRoleMapping);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        // Find user
        UserAccount userAccount = userAccountRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"));

        // Check account
        if (Boolean.FALSE.equals(
                userAccount.getEnabled())) {

            throw new AccountDisabledException(
                    "Account is disabled");
        }

        // Check whether account is locked
        if (Boolean.TRUE.equals(
                userAccount.getLocked())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        // Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                userAccount.getPasswordHash())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password");
        }

        return authTokenService.issueLoginResponse(userAccount.getId());
    }

    // =========================================================
    // REFRESH ACCESS TOKEN
    // =========================================================
    @Override
    @Transactional(noRollbackFor = {
            InvalidRefreshTokenException.class,
            RefreshTokenReuseException.class,
            AccountDisabledException.class
    })
    public LoginResponse refreshAccessToken(
        RefreshTokenRequest request
    ) {
        String tokenHash = hashRefreshTokenRequest(request);
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        LocalDateTime now = LocalDateTime.now();
        UserAccount userAccount = refreshToken.getUserAccount();

        if (refreshToken.getRevokedAt() != null) {
            refreshTokenRepository.revokeAllActiveByUserAccountId(userAccount.getId(), now);
            throw new RefreshTokenReuseException("Refresh token reuse detected; all sessions were revoked");
        }

        if (!refreshToken.getExpiresAt().isAfter(now)) {
            refreshToken.setRevokedAt(now);
            refreshTokenRepository.save(refreshToken);
            throw new ExpiredRefreshTokenException("Refresh token expired");
        }

        if (Boolean.FALSE.equals(userAccount.getEnabled()) || Boolean.TRUE.equals(userAccount.getLocked())) {
            refreshTokenRepository.revokeAllActiveByUserAccountId(userAccount.getId(), now);
            throw new AccountDisabledException("Account is disabled or locked");
        }

        refreshToken.setRevokedAt(now);
        refreshTokenRepository.save(refreshToken);

        return authTokenService.issueLoginResponse(userAccount);
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenHashForUpdate(hashRefreshTokenRequest(request))
                .filter(refreshToken -> refreshToken.getRevokedAt() == null)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(refreshToken);
                });
    }

    private String hashRefreshTokenRequest(RefreshTokenRequest request) {
        if (request == null || request.getRefreshToken() == null || request.getRefreshToken().isBlank()) {
            throw new InvalidRefreshTokenException("Refresh token is required");
        }
        return RefreshToken.hashToken(request.getRefreshToken());
    }

}
