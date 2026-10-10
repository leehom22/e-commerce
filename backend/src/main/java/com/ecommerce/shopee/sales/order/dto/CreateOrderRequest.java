package com.ecommerce.shopee.sales.order.dto;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
    @NotNull Long userId,
    @NotNull Long addressId,
    Long couponId,
    @NotNull
    @DecimalMin("0.00") 
    BigDecimal shippingFee,
    @NotNull 
    @DecimalMin("0.00") 
    BigDecimal tax,
    @NotEmpty 
    List<@Valid OrderItemRequest> items
){}