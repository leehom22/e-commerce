package com.ecommerce.shopee.sales.order.event;

import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onPaymentStatusChanged(PaymentStatusChangedEvent event) {
        if (event.newStatus() == PaymentStatus.FAILED) {
            orderService.cancelPendingOrderAfterPaymentFailure(event.orderId());
        } else if (event.newStatus() == PaymentStatus.PAID) {
            Order order = loadOrderForUpdate(event.orderId());
            if (order.getStatus() == OrderStatus.PENDING) {
                order.transitionTo(OrderStatus.PAID);
                orderRepository.save(order);
            } else if (!isAtOrPastPaid(order.getStatus())) {
                order.transitionTo(OrderStatus.PAID);
            }
        } else if (event.newStatus() == PaymentStatus.REFUNDED) {
            Order order = loadOrderForUpdate(event.orderId());
            if (order.getStatus() != OrderStatus.REFUNDED) {
                order.transitionTo(OrderStatus.REFUNDED);
                orderRepository.save(order);
            }   
        }
    }

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onShipmentStatusChanged(ShipmentStatusChangedEvent event) {
        if (event.newStatus() == ShipmentStatus.SHIPPED) {
            Order order = loadOrderForUpdate(event.orderId());
            if (order.getStatus() == OrderStatus.PAID
                    || order.getStatus() == OrderStatus.CONFIRMED
                    || order.getStatus() == OrderStatus.PROCESSING) {
                order.transitionTo(OrderStatus.SHIPPED);
                orderRepository.save(order);
            } else if (!isAtOrPastShipped(order.getStatus())) {
                order.transitionTo(OrderStatus.SHIPPED);
            }
        } else if (event.newStatus() == ShipmentStatus.DELIVERED) {
            Order order = loadOrderForUpdate(event.orderId());
            if (order.getStatus() == OrderStatus.SHIPPED) {
                order.transitionTo(OrderStatus.DELIVERED);
                orderRepository.save(order);
            } else if (!isAtOrPastDelivered(order.getStatus())) {
                order.transitionTo(OrderStatus.DELIVERED);
            }
        }
    }

    private Order loadOrderForUpdate(Long orderId) {
        return orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    private boolean isAtOrPastPaid(OrderStatus status) {
        return switch (status) {
            case PAID, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, COMPLETED -> true;
            case PENDING, CANCELLED, REFUNDED -> false;
        };
    }

    private boolean isAtOrPastShipped(OrderStatus status) {
        return status == OrderStatus.SHIPPED
                || status == OrderStatus.DELIVERED
                || status == OrderStatus.COMPLETED
                || status == OrderStatus.REFUNDED;
    }

    private boolean isAtOrPastDelivered(OrderStatus status) {
        return status == OrderStatus.DELIVERED
                || status == OrderStatus.COMPLETED
                || status == OrderStatus.REFUNDED;
    }
}
