package com.ecommerce.shopee.auth.service;

import com.ecommerce.shopee.auth.dto.LoginRequest;
import com.ecommerce.shopee.auth.dto.LoginResponse;
import com.ecommerce.shopee.auth.dto.RefreshTokenRequest;
import com.ecommerce.shopee.auth.dto.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refreshAccessToken(
        RefreshTokenRequest request 
    );

    void logout(RefreshTokenRequest request);
}
