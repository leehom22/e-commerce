package com.ecommerce.shopee.auth.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.dto.LoginRequest;
import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.dto.RegisterRequest;
import com.ecommerce.shopee.auth.exception.runtimeException.AccountDisabledException;
import com.ecommerce.shopee.auth.exception.runtimeException.EmailAlreadyRegisteredException;
import com.ecommerce.shopee.auth.exception.runtimeException.InvalidCredentialsException;
import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.auth.role.Role;
import com.ecommerce.shopee.auth.role.RoleRepository;
import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRole;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.auth.security.JwtService;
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
    private final JwtService jwtService;
    private final UserMapper userMapper;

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
                .orElseThrow(() -> new RuntimeException("CUSTOMER role not found"));

        UserRole userRoleMapping = new UserRole();

        userRoleMapping.setUserAccount(userAccount);
        userRoleMapping.setRole(userRole);
        userRoleRepository.save(userRoleMapping);
    }

    @Override
    @Transactional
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

        // Generate access token
        String accessToken = jwtService.generateToken(
                userAccount.getId(),
                userAccount.getEmail());

        // Generate refresh token
        String refreshTokenValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUserAccount(userAccount);
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setExpiresAt(
                LocalDateTime.now().plusDays(7));

        refreshTokenRepository.save(refreshToken);

        // Get roles
        List<String> roles = userRoleRepository
                .findByUserAccountId(
                        userAccount.getId())
                .stream()
                .map(userRole -> userRole.getRole().getName().name())
                .toList();

        // Build response
        LoginResponse response = new LoginResponse();

        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshTokenValue);
        response.setUserId(userAccount.getId());
        response.setEmail(userAccount.getEmail());
        response.setRoles(roles);

        return response;
    }

    // =========================================================
    // REFRESH ACCESS TOKEN
    // =========================================================
    @Override
    @Transactional
    public LoginResponse refreshAccessToken(
        RefreshTokenRequest request
    ) {
        // 1. Find refresh token 
        RefreshToken refreshToken =
                        refreshTokenRepository.findByToken(request.getRefreshToken()
                )
                // TODO: Custom exception 
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        // 2. Check expiration
        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
                refreshTokenRepository.delete(refreshToken);
                // TODO: Custome exception
                throw new RuntimeException("Refresh token expires");
        }

        // Get user
        UserAccount userAccount = refreshToken.getUserAccount();

        // 4. Check account
        if(Boolean.FALSE.equals(userAccount.getEnabled())) {
                throw new RuntimeException("Account is disabled");
        };

        // 5. Generate NEW access token 
        String newAccessToken = jwtService.generateToken(
                userAccount.getId(), userAccount.getEmail());

        // 6. Return response
        return createLoginResponse(
                userAccount,
                newAccessToken,
                refreshToken.getToken()
        );
    }

    // =========================================================
    // HELPER
    // =========================================================
    private LoginResponse createLoginResponse(
        UserAccount userAccount,
        String accessToken,
        String refreshToken
    ) {
        List<String> roles = userRoleRepository.findByUserAccountId(userAccount.getId())
                                .stream()
                                .map(userRole -> userRole.getRole().getName().name()).toList();

        LoginResponse response = new LoginResponse();

        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setUserId(userAccount.getId());
        response.setEmail(userAccount.getEmail());
        response.setRoles(roles);

        return response;
    }
}
