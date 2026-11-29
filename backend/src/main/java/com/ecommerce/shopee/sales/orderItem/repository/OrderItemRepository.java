package com.ecommerce.shopee.sales.orderItem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findBySellerIdAndOrderId(Long sellerId, Long orderId);
    List<OrderItem> findBySellerId(Long sellerId);
}
