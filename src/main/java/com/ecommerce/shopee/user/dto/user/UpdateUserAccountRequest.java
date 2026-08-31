package com.ecommerce.shopee.user.dto.user;

import lombok.Data;

@Data
public class UpdateUserAccountRequest {
    private String email;
    private String password;
    private Boolean enabled;
    private Boolean locked;
}
