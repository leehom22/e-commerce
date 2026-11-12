package com.ecommerce.shopee.seller.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitSellerApplicationRequest {
    @NotBlank
    @Size(max = 150)
    private String shopName;

    @NotBlank
    @Size(max = 255)
    private String businessContact;

    @Size(max = 1000)
    private String description;
}
