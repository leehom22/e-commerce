package com.ecommerce.shopee.auth.service;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.auth.security.JwtService;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service
public class AuthTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserAccountRepository userAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRoleRepository userRoleRepository;
    private final JwtService jwtService;

    public AuthTokenService(
            UserAccountRepository userAccountRepository,
            RefreshTokenRepository refreshTokenRepository,
            UserRoleRepository userRoleRepository,
            JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRoleRepository = userRoleRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public LoginResponse issueLoginResponse(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        return issueLoginResponse(userAccount);
    }

    public LoginResponse issueLoginResponse(UserAccount userAccount) {
        String accessToken = jwtService.generateToken(userAccount.getId(), userAccount.getEmail());
        String refreshTokenValue = generateRefreshTokenValue();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserAccount(userAccount);
        refreshToken.setTokenHash(RefreshToken.hashToken(refreshTokenValue));
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(refreshToken);

        return createLoginResponse(userAccount, accessToken, refreshTokenValue);
    }

    public LoginResponse createLoginResponse(
            UserAccount userAccount,
            String accessToken,
            String refreshTokenValue) {
        List<String> roles = userRoleRepository.findByUserAccountId(userAccount.getId())
                .stream()
                .map(userRole -> userRole.getRole().getName().name())
                .toList();

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshTokenValue);
        response.setUserId(userAccount.getId());
        response.setEmail(userAccount.getEmail());
        response.setRoles(roles);
        return response;
    }

    private String generateRefreshTokenValue() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
