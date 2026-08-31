package com.ecommerce.shopee.user.dto.address;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressResponse {
    private Long id;

    private String receiverName;
    private String phone;
    private String country;
    private String state;
    private String city;
    private String postcode;

    private String addressLine1;
    private String addressLine2;
    private Boolean defaultAddress;
}
