package com.ecommerce.shopee.sales.payment.service;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.event.PaymentStatusChangedEvent;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.payment.Payment;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatusRequest;
import com.ecommerce.shopee.sales.payment.exception.InvalidPaymentTransitionException;
import com.ecommerce.shopee.sales.payment.mapper.PaymentMapper;
import com.ecommerce.shopee.sales.payment.repository.PaymentRepository;

class PaymentServiceImplTest {

    private PaymentRepository repository;
    private PaymentMapper mapper;
    private ApplicationEventPublisher eventPublisher;
    private PaymentServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentRepository.class);
        mapper = mock(PaymentMapper.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        service = new PaymentServiceImpl(repository, mock(OrderRepository.class), mapper, eventPublisher);
    }

    @Test
    void updateStatusPublishesPaymentStatusChangedEvent() {
        Order order = Order.builder().id(42L).build();
        Payment payment = Payment.builder().id(7L).order(order).status(PaymentStatus.PENDING).build();
        when(repository.findById(7L)).thenReturn(Optional.of(payment));
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(7L, new PaymentStatusRequest(PaymentStatus.PAID));

        verify(eventPublisher).publishEvent(new PaymentStatusChangedEvent(42L, PaymentStatus.PENDING, PaymentStatus.PAID));
    }

    @Test
    void updateStatusRejectsPaidWithoutVerifiedGatewayConfirmation() {
        Payment payment = Payment.builder()
                .id(8L)
                .status(PaymentStatus.PENDING)
                .build();
        when(repository.findById(8L)).thenReturn(Optional.of(payment));

        assertThrows(InvalidPaymentTransitionException.class,
                () -> service.updateStatus(8L, new PaymentStatusRequest(PaymentStatus.PAID)));
    }
}
