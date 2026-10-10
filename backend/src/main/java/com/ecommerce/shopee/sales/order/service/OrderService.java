package com.ecommerce.shopee.sales.order.service;

import java.util.List;

import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;

public interface OrderService {
    OrderResponse create(CreateOrderRequest request);
    OrderResponse getById(Long id);
    List<OrderResponse> getByUser(Long userId);
    List<OrderResponse> getAll();
    List<OrderResponse> getByStatus(OrderStatus status);
    OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request);
    void delete(Long id);
}
