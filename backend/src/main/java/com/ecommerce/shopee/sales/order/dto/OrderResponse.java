package com.ecommerce.shopee.sales.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemResponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class OrderResponse {
    Long id;
    Long userId;
    Long addressId;
    Long couponId;
    String receiverName;
    String phone;
    String addressLine1;
    String addressLine2;
    String city;
    String postcode;
    OrderStatus status;
    BigDecimal subtotal;
    BigDecimal shippingFee;
    BigDecimal tax;
    BigDecimal totalPrice;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    List<OrderItemResponse> items;
}
