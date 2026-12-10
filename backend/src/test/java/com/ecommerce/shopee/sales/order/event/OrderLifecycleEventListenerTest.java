package com.ecommerce.shopee.sales.order.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

class OrderLifecycleEventListenerTest {

    private OrderRepository orderRepository;
    private OrderLifecycleEventListener listener;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        listener = new OrderLifecycleEventListener(orderRepository);
    }

    @Test
    void paymentPaidTransitionsPendingOrderToPaid() {
        Order order = Order.builder().id(1L).status(OrderStatus.PENDING).build();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        listener.onPaymentStatusChanged(new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID));

        assertEquals(OrderStatus.PAID, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void paymentPaidRejectsCancelledOrder() {
        Order order = Order.builder().id(1L).status(OrderStatus.CANCELLED).build();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ResourceConflictException.class, () ->
                listener.onPaymentStatusChanged(new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID)));

        verify(orderRepository, never()).save(order);
    }

    @Test
    void shipmentShippedTransitionsPaidOrderToShipped() {
        Order order = Order.builder().id(2L).status(OrderStatus.PAID).build();
        when(orderRepository.findById(2L)).thenReturn(Optional.of(order));

        listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(2L, ShipmentStatus.PENDING, ShipmentStatus.SHIPPED));

        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shipmentDeliveredTransitionsShippedOrderToDelivered() {
        Order order = Order.builder().id(3L).status(OrderStatus.SHIPPED).build();
        when(orderRepository.findById(3L)).thenReturn(Optional.of(order));

        listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(3L, ShipmentStatus.SHIPPED, ShipmentStatus.DELIVERED));

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shipmentDeliveredRejectsPendingOrder() {
        Order order = Order.builder().id(4L).status(OrderStatus.PENDING).build();
        when(orderRepository.findById(4L)).thenReturn(Optional.of(order));

        assertThrows(ResourceConflictException.class, () ->
                listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(4L, ShipmentStatus.SHIPPED, ShipmentStatus.DELIVERED)));

        verify(orderRepository, never()).save(order);
    }
}
