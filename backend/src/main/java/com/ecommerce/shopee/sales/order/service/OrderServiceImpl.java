package com.ecommerce.shopee.sales.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.sales.coupon.repository.CouponRepository;
import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.mapper.OrderMapper;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;
import com.ecommerce.shopee.sales.orderItem.mapper.OrderItemMapper;
import com.ecommerce.shopee.user.address.AddressRepository;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
@Transactional 
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final UserAccountRepository userAccountRepository;
    private final CouponRepository couponRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override 
    public OrderResponse create(CreateOrderRequest request) {
        Order order = orderMapper.toEntity(request);
        // userId, addressId, couponId

        List<OrderItem> items = request.items().stream().map(
            itemRequest -> {
                OrderItem item = orderItemMapper.toEntity(itemRequest);
                item.setOrder(order);
                item.setTotalPrice(
                    item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                );
                return item;
            }
        ).toList();

        order.setItems(new ArrayList<>(items));
        order.setSubtotal(items.stream()
            .map(OrderItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
        order.setTotalPrice(
            order.getSubtotal()
                .add(order.getShippingFee())
                .add(order.getTax())
        );
        // Set Address, User, Coupon
        order.setAddress(addressRepository.findById(request.addressId()).orElseThrow(() -> new RuntimeException("Address not found")));
        order.setUser(userAccountRepository.findById(request.userId()).orElseThrow(() -> new RuntimeException("User not found")));
        order.setCoupon(couponRepository.findById(request.couponId()).orElseThrow(() -> new RuntimeException("Coupon not found")));
        
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return orderMapper.toResponse(orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getByUser(Long userId) {
        return orderRepository.findByUserId(userId).stream().map(orderMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(orderMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).stream().map(orderMapper::toResponse).toList();
    }

    @Override
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
        order.setStatus(request.status());
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new EntityNotFoundException("Order not found: " + id);
        }
        orderRepository.deleteById(id);
    }

}
