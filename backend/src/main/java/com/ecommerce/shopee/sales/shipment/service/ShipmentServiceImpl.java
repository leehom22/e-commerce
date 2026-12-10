package com.ecommerce.shopee.sales.shipment.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.event.ShipmentStatusChangedEvent;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.shipment.Shipment;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentRequest;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentResponse;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatusRequest;
import com.ecommerce.shopee.sales.shipment.mapper.ShipmentMapper;
import com.ecommerce.shopee.sales.shipment.repository.ShipmentRepository;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;

@Service 
@Transactional 
public class ShipmentServiceImpl implements ShipmentService{
    private final ShipmentRepository repository;
    private final OrderRepository orderRepository;
    private final ShipmentMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public ShipmentServiceImpl(
            ShipmentRepository repository,
            OrderRepository orderRepository,
            ShipmentMapper mapper,
            ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    public ShipmentResponse create(ShipmentRequest request) {
        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.orderId()));
        repository.findByTrackingNumber(request.trackingNumber()).ifPresent(s -> {
            throw new IllegalArgumentException("Tracking number already exists");
        });
        Shipment shipment = mapper.toEntity(request);
        shipment.setOrder(order);
        return mapper.toResponse(repository.save(shipment));
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + id)));
    }

    @Transactional(readOnly = true)
    public List<ShipmentResponse> getByOrder(Long orderId) {
        return repository.findByOrderId(orderId).stream().map(mapper::toResponse).toList();
    }

    public ShipmentResponse updateStatus(Long id, ShipmentStatusRequest request) {
        Shipment shipment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + id));
        ShipmentStatus previousStatus = shipment.getStatus();
        shipment.setStatus(request.status());
        if (request.status() == ShipmentStatus.SHIPPED && shipment.getShippedAt() == null)
            shipment.setShippedAt(LocalDateTime.now());
        if (request.status() == ShipmentStatus.DELIVERED && shipment.getDeliveredAt() == null)
            shipment.setDeliveredAt(LocalDateTime.now());
        Shipment saved = repository.save(shipment);
        if (previousStatus != request.status()) {
            eventPublisher.publishEvent(
                    new ShipmentStatusChangedEvent(saved.getOrder().getId(), previousStatus, request.status()));
        }
        return mapper.toResponse(saved);
    }
}
