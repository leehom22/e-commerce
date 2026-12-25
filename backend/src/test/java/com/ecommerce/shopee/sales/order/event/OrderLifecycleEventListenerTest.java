package com.ecommerce.shopee.sales.order.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.order.service.OrderServiceImpl;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

class OrderLifecycleEventListenerTest {

    private OrderRepository orderRepository;
    private OrderServiceImpl orderService;
    private OrderLifecycleEventListener listener;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        orderService = mock(OrderServiceImpl.class);
        listener = new OrderLifecycleEventListener(orderRepository, orderService);
    }

    @Test
    void paymentPaidTransitionsPendingOrderToPaid() {
        Order order = Order.builder().id(1L).status(OrderStatus.PENDING).build();
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));

        listener.onPaymentStatusChanged(new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID));

        assertEquals(OrderStatus.PAID, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void repeatedPaymentPaidEventDoesNotRepeatTransition() {
        Order order = Order.builder().id(1L).status(OrderStatus.PENDING).build();
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));
        PaymentStatusChangedEvent event = new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID);

        listener.onPaymentStatusChanged(event);
        listener.onPaymentStatusChanged(event);

        assertEquals(OrderStatus.PAID, order.getStatus());
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void repeatedPaymentPaidEventDoesNotRegressAdvancedOrder() {
        Order order = Order.builder().id(1L).status(OrderStatus.SHIPPED).build();
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));

        listener.onPaymentStatusChanged(
                new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID));

        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepository, never()).save(order);
    }

    @Test
    void paymentPaidRejectsCancelledOrder() {
        Order order = Order.builder().id(1L).status(OrderStatus.CANCELLED).build();
        when(orderRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(order));

        assertThrows(ResourceConflictException.class, () ->
                listener.onPaymentStatusChanged(new PaymentStatusChangedEvent(1L, PaymentStatus.PENDING, PaymentStatus.PAID)));

        verify(orderRepository, never()).save(order);
    }

    @Test
    void shipmentShippedTransitionsPaidOrderToShipped() {
        Order order = Order.builder().id(2L).status(OrderStatus.PAID).build();
        when(orderRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(order));

        listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(2L, ShipmentStatus.PENDING, ShipmentStatus.SHIPPED));

        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shipmentDeliveredTransitionsShippedOrderToDelivered() {
        Order order = Order.builder().id(3L).status(OrderStatus.SHIPPED).build();
        when(orderRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(order));

        listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(3L, ShipmentStatus.SHIPPED, ShipmentStatus.DELIVERED));

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void shipmentDeliveredRejectsPendingOrder() {
        Order order = Order.builder().id(4L).status(OrderStatus.PENDING).build();
        when(orderRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(order));

        assertThrows(ResourceConflictException.class, () ->
                listener.onShipmentStatusChanged(new ShipmentStatusChangedEvent(4L, ShipmentStatus.SHIPPED, ShipmentStatus.DELIVERED)));

        verify(orderRepository, never()).save(order);
    }

    @Test
    void repeatedEarlierShipmentEventDoesNotRegressDeliveredOrder() {
        Order order = Order.builder().id(5L).status(OrderStatus.DELIVERED).build();
        when(orderRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(order));

        listener.onShipmentStatusChanged(
                new ShipmentStatusChangedEvent(5L, ShipmentStatus.PENDING, ShipmentStatus.SHIPPED));

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        verify(orderRepository, never()).save(order);
    }
}
