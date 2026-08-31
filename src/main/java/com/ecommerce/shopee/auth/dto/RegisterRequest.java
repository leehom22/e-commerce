package com.ecommerce.shopee.auth.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    
    private String email;
    private String password;

    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;
}
