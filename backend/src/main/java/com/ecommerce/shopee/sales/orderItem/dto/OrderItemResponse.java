package com.ecommerce.shopee.sales.orderItem.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data 
public class OrderItemResponse {
    Long id;
    Long variantId;
    BigDecimal price;
    Integer quantity;
    BigDecimal discount;
    BigDecimal totalPrice;
}
