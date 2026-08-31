package com.ecommerce.shopee.auth.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    
    private String accessToken;
    private String refreshToken;

    private Long userId;
    private String email;

    private List<String> roles;
}
