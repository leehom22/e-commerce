package com.ecommerce.shopee.sales.order.dto;

import java.util.List;

import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
    @NotNull Long userId,
    @NotNull Long addressId,
    Long couponId,
    @NotEmpty 
    List<@Valid OrderItemRequest> items
){}
