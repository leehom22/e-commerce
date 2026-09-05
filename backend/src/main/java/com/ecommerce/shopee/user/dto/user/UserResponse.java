package com.ecommerce.shopee.user.dto.user;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.shopee.user.dto.address.AddressResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private Boolean enabled;
    private Boolean locked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;

    private List<AddressResponse> addresses;
}
