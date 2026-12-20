package com.ecommerce.shopee.sales.orderItem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class OrderItemRequest {
    @NotNull Long variantId;
    @NotNull @Min(1) Integer quantity;
}
