package com.ecommerce.shopee.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.auth.refreshToken.RefreshToken;
import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.auth.security.JwtService;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

class AuthTokenServiceTest {

    private UserAccountRepository userAccountRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private UserRoleRepository userRoleRepository;
    private AuthTokenService service;

    @BeforeEach
    void setUp() {
        userAccountRepository = mock(UserAccountRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        userRoleRepository = mock(UserRoleRepository.class);
        JwtService jwtService = mock(JwtService.class);
        service = new AuthTokenService(
                userAccountRepository,
                refreshTokenRepository,
                userRoleRepository,
                jwtService);
        when(jwtService.generateToken(7L, "user@example.com")).thenReturn("access-token");
        when(userRoleRepository.findByUserAccountId(7L)).thenReturn(List.of());
    }

    @Test
    void loginReturnsRawRefreshTokenAndPersistsOnlyItsHash() {
        UserAccount account = new UserAccount();
        account.setId(7L);
        account.setEmail("user@example.com");
        when(userAccountRepository.findById(7L)).thenReturn(java.util.Optional.of(account));

        var response = service.issueLoginResponse(7L);

        assertEquals("access-token", response.getAccessToken());
        assertNotEquals(response.getRefreshToken(), RefreshToken.hashToken(response.getRefreshToken()));
        org.mockito.ArgumentCaptor<RefreshToken> tokenCaptor = org.mockito.ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        RefreshToken stored = tokenCaptor.getValue();
        assertEquals(RefreshToken.hashToken(response.getRefreshToken()), stored.getTokenHash());
        assertEquals(account, stored.getUserAccount());
    }
}
