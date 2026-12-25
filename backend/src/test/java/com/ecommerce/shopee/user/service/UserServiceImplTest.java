package com.ecommerce.shopee.user.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.shopee.auth.refreshToken.RefreshTokenRepository;
import com.ecommerce.shopee.user.dto.user.UpdateUserAccountRequest;
import com.ecommerce.shopee.user.dto.user.UserResponse;
import com.ecommerce.shopee.user.mapper.AddressMapper;
import com.ecommerce.shopee.user.mapper.UserMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;
import com.ecommerce.shopee.user.userProfile.UserProfileRepository;

class UserServiceImplTest {

    private UserAccountRepository userAccountRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private UserMapper userMapper;
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        UserProfileRepository userProfileRepository = mock(UserProfileRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        userMapper = mock(UserMapper.class);
        AddressMapper addressMapper = mock(AddressMapper.class);
        service = new UserServiceImpl(
                userProfileRepository,
                userAccountRepository,
                refreshTokenRepository,
                passwordEncoder,
                userMapper,
                addressMapper);
    }

    @Test
    void disablingAccountRevokesAllActiveRefreshTokens() {
        UserAccount account = new UserAccount();
        account.setId(12L);
        account.setEnabled(true);
        when(userAccountRepository.findById(12L)).thenReturn(Optional.of(account));
        when(userAccountRepository.save(account)).thenReturn(account);
        when(userMapper.toResponse(account)).thenReturn(new UserResponse());
        UpdateUserAccountRequest request = new UpdateUserAccountRequest();
        request.setEnabled(false);

        service.updateUserAccount(request, 12L);

        verify(refreshTokenRepository).revokeAllActiveByUserAccountId(12L, any());
    }
}
