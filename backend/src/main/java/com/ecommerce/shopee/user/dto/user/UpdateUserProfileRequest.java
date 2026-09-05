package com.ecommerce.shopee.user.dto.user;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UpdateUserProfileRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dob;
    private String avatarUrl;
}
