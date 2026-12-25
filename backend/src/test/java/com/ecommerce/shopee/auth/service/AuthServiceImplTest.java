package com.ecommerce.shopee.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.exception.runtimeException.ExpiredRefreshTokenException;
import com.ecommerce.shopee.auth.exception.runtimeException.RefreshTokenReuseException;
import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.auth.role.RoleRepository;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.user.mapper.UserMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

class AuthServiceImplTest {

    private UserAccountRepository userAccountRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private AuthTokenService authTokenService;
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        userAccountRepository = mock(UserAccountRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        RoleRepository roleRepository = mock(RoleRepository.class);
        UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        UserMapper userMapper = mock(UserMapper.class);
        authTokenService = mock(AuthTokenService.class);
        service = new AuthServiceImpl(
                userAccountRepository,
                passwordEncoder,
                roleRepository,
                userRoleRepository,
                refreshTokenRepository,
                userMapper,
                authTokenService);
    }

    @Test
    void refreshRotatesTokenAndStoresOnlyItsHash() {
        String oldValue = "current-refresh-token";
        RefreshToken oldToken = activeToken(oldValue);
        UserAccount account = oldToken.getUserAccount();
        LoginResponse response = new LoginResponse();
        response.setRefreshToken("replacement-refresh-token");
        when(refreshTokenRepository.findByTokenHashForUpdate(RefreshToken.hashToken(oldValue)))
                .thenReturn(Optional.of(oldToken));
        when(authTokenService.issueLoginResponse(account)).thenReturn(response);

        LoginResponse actual = service.refreshAccessToken(new RefreshTokenRequest(oldValue));

        assertEquals(response, actual);
        assertNotEquals(oldValue, oldToken.getTokenHash());
        assertEquals(64, oldToken.getTokenHash().length());
        assertEquals(RefreshToken.hashToken(oldValue), oldToken.getTokenHash());
        assertNotNull(oldToken.getRevokedAt());
        verify(refreshTokenRepository).save(oldToken);
        verify(authTokenService).issueLoginResponse(account);
    }

    @Test
    void reuseOfRotatedTokenRevokesAllActiveSessions() {
        String oldValue = "already-used-token";
        RefreshToken oldToken = activeToken(oldValue);
        oldToken.setRevokedAt(LocalDateTime.now().minusMinutes(1));
        when(refreshTokenRepository.findByTokenHashForUpdate(RefreshToken.hashToken(oldValue)))
                .thenReturn(Optional.of(oldToken));

        assertThrows(RefreshTokenReuseException.class,
                () -> service.refreshAccessToken(new RefreshTokenRequest(oldValue)));

        verify(refreshTokenRepository).revokeAllActiveByUserAccountId(42L, org.mockito.ArgumentMatchers.any());
        verify(authTokenService, never()).issueLoginResponse(oldToken.getUserAccount());
    }

    @Test
    void expiredRefreshTokenIsRevokedAndRejectedAsExpired() {
        String oldValue = "expired-token";
        RefreshToken oldToken = activeToken(oldValue);
        oldToken.setExpiresAt(LocalDateTime.now().minusSeconds(1));
        when(refreshTokenRepository.findByTokenHashForUpdate(RefreshToken.hashToken(oldValue)))
                .thenReturn(Optional.of(oldToken));

        assertThrows(ExpiredRefreshTokenException.class,
                () -> service.refreshAccessToken(new RefreshTokenRequest(oldValue)));

        assertNotNull(oldToken.getRevokedAt());
        verify(refreshTokenRepository).save(oldToken);
    }

    @Test
    void logoutRevokesOnlyThePresentedSession() {
        String value = "logout-token";
        RefreshToken token = activeToken(value);
        when(refreshTokenRepository.findByTokenHashForUpdate(RefreshToken.hashToken(value)))
                .thenReturn(Optional.of(token));

        service.logout(new RefreshTokenRequest(value));

        assertNotNull(token.getRevokedAt());
        verify(refreshTokenRepository).save(token);
    }

    @Test
    void logoutOfUnknownTokenIsIdempotent() {
        String value = "unknown-token";
        when(refreshTokenRepository.findByTokenHashForUpdate(RefreshToken.hashToken(value)))
                .thenReturn(Optional.empty());

        service.logout(new RefreshTokenRequest(value));

        verify(refreshTokenRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private RefreshToken activeToken(String rawToken) {
        UserAccount account = new UserAccount();
        account.setId(42L);
        account.setEmail("user@example.com");
        account.setEnabled(true);
        account.setLocked(false);

        RefreshToken token = new RefreshToken();
        token.setUserAccount(account);
        token.setTokenHash(RefreshToken.hashToken(rawToken));
        token.setExpiresAt(LocalDateTime.now().plusDays(1));
        return token;
    }

}
