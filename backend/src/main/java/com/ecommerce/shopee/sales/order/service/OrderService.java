package com.ecommerce.shopee.sales.order.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;

public interface OrderService {
    OrderResponse create(CreateOrderRequest request, Long authenticatedUserId);
    OrderResponse getById(Long id);
    Page<OrderResponse> getByUser(Long userId, Pageable pageable);
    Page<OrderResponse> getAll(Pageable pageable);
    Page<OrderResponse> getByStatus(OrderStatus status, Pageable pageable);
    OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request);
    void delete(Long id);
}
