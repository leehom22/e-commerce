package com.ecommerce.shopee.sales.payment.service;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.payment.Payment;
import com.ecommerce.shopee.sales.payment.dto.PaymentRequest;
import com.ecommerce.shopee.sales.payment.dto.PaymentResponse;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatusRequest;
import com.ecommerce.shopee.sales.payment.mapper.PaymentMapper;
import com.ecommerce.shopee.sales.payment.repository.PaymentRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository repository;
    private final OrderRepository orderRepository;
    private final PaymentMapper mapper;

    public PaymentServiceImpl(
            PaymentRepository repository,
            OrderRepository orderRepository,
            PaymentMapper mapper) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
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
        payment.setStatus(request.status());
        if (request.status() == PaymentStatus.PAID) payment.setPaidAt(LocalDateTime.now());
        return mapper.toResponse(repository.save(payment));
    } 
}
