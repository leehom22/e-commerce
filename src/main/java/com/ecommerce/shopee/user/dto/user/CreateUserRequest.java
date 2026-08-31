package com.ecommerce.shopee.user.dto.user;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.shopee.user.address.Address;
import com.ecommerce.shopee.user.userProfile.UserProfile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    private String email;
    private String password;

    private Boolean enabled;
    private Boolean locked;

    // UserProfil
    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;
    
    // address
    private List<Address> addresses = new ArrayList<>();
}
