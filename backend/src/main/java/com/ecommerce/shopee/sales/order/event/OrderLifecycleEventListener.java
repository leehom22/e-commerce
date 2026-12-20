package com.ecommerce.shopee.sales.order.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.order.service.OrderServiceImpl;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

@Component
public class OrderLifecycleEventListener {

    private final OrderRepository orderRepository;
    private final OrderServiceImpl orderService;

    public OrderLifecycleEventListener(OrderRepository orderRepository, OrderServiceImpl orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @EventListener
    public void onPaymentStatusChanged(PaymentStatusChangedEvent event) {
        if (event.newStatus() == PaymentStatus.FAILED) {
            orderService.cancelPendingOrderAfterPaymentFailure(event.orderId());
        } else if (event.newStatus() == PaymentStatus.PAID) {
            Order order = loadOrder(event.orderId());
            if (order.getStatus() != OrderStatus.PAID) {
                order.transitionTo(OrderStatus.PAID);
                orderRepository.save(order);
            }
        } else if (event.newStatus() == PaymentStatus.REFUNDED) {
            Order order = loadOrder(event.orderId());
            if (order.getStatus() != OrderStatus.REFUNDED) {
                order.transitionTo(OrderStatus.REFUNDED);
                orderRepository.save(order);
            }
        }
    }

    @EventListener
    public void onShipmentStatusChanged(ShipmentStatusChangedEvent event) {
        if (event.newStatus() == ShipmentStatus.SHIPPED) {
            Order order = loadOrder(event.orderId());
            if (order.getStatus() != OrderStatus.SHIPPED) {
                order.transitionTo(OrderStatus.SHIPPED);
                orderRepository.save(order);
            }
        } else if (event.newStatus() == ShipmentStatus.DELIVERED) {
            Order order = loadOrder(event.orderId());
            if (order.getStatus() != OrderStatus.DELIVERED) {
                order.transitionTo(OrderStatus.DELIVERED);
                orderRepository.save(order);
            }
        }
    }

    private Order loadOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
