package com.ecommerce.shopee.sales.orderItem.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class OrderItemRequest {
    @NotNull Long variantId;
    @NotNull @DecimalMin("0.00") BigDecimal price;
    @NotNull @Min(1) Integer quantity;
    @NotNull @DecimalMin("0.00") BigDecimal discount;
}
