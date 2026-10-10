package com.ecommerce.shopee.sales.order.dto;

import com.ecommerce.shopee.sales.order.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
    @NotNull 
    OrderStatus status
) {
}
