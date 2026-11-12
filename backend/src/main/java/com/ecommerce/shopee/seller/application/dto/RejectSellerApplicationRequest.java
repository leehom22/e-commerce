package com.ecommerce.shopee.seller.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectSellerApplicationRequest {
    @NotBlank
    @Size(max = 1000)
    private String reason;
}
