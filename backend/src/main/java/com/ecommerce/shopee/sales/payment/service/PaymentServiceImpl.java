package com.ecommerce.shopee.sales.payment.service;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.sales.payment.exception.InvalidPaymentTransitionException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.event.PaymentStatusChangedEvent;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.payment.Payment;
import com.ecommerce.shopee.sales.payment.dto.PaymentRequest;
import com.ecommerce.shopee.sales.payment.dto.PaymentResponse;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatusRequest;
import com.ecommerce.shopee.sales.payment.mapper.PaymentMapper;
import com.ecommerce.shopee.sales.payment.repository.PaymentRepository;

import java.util.List;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;
    private final OrderRepository orderRepository;
    private final PaymentMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentServiceImpl(
            PaymentRepository repository,
            OrderRepository orderRepository,
            PaymentMapper mapper,
            ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    public PaymentResponse create(PaymentRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.orderId()));
        Payment payment = mapper.toEntity(request);
        payment.setOrder(order);
        return mapper.toResponse(repository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id)));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getByOrder(Long orderId) {
        return repository.findByOrderId(orderId).stream().map(mapper::toResponse).toList();
    }

    public PaymentResponse updateStatus(Long id, PaymentStatusRequest request) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        if (request.status() == PaymentStatus.PAID) {
            throw new InvalidPaymentTransitionException("Payment can only be marked paid by verified gateway confirmation");
        }
        PaymentStatus previousStatus = payment.getStatus();
        payment.transitionTo(request.status());
        Payment saved = repository.save(payment);
        if (previousStatus != request.status()) {
            eventPublisher.publishEvent(
                    new PaymentStatusChangedEvent(saved.getOrder().getId(), previousStatus, saved.getStatus()));
        }
        return mapper.toResponse(saved);
    } 
}
