package com.ecommerce.shopee.sales.shipment.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.order.event.ShipmentStatusChangedEvent;
import com.ecommerce.shopee.sales.order.repository.OrderRepository;
import com.ecommerce.shopee.sales.shipment.Shipment;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatusRequest;
import com.ecommerce.shopee.sales.shipment.mapper.ShipmentMapper;
import com.ecommerce.shopee.sales.shipment.repository.ShipmentRepository;

class ShipmentServiceImplTest {

    private ShipmentRepository repository;
    private ShipmentMapper mapper;
    private ApplicationEventPublisher eventPublisher;
    private ShipmentServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ShipmentRepository.class);
        mapper = mock(ShipmentMapper.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        service = new ShipmentServiceImpl(repository, mock(OrderRepository.class), mapper, eventPublisher);
    }

    @Test
    void updateStatusPublishesShipmentStatusChangedEvent() {
        Order order = Order.builder().id(99L).build();
        Shipment shipment = Shipment.builder().id(11L).order(order).status(ShipmentStatus.SHIPPED).build();
        when(repository.findById(11L)).thenReturn(Optional.of(shipment));
        when(repository.save(any(Shipment.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(11L, new ShipmentStatusRequest(ShipmentStatus.DELIVERED));

        verify(eventPublisher).publishEvent(new ShipmentStatusChangedEvent(99L, ShipmentStatus.SHIPPED, ShipmentStatus.DELIVERED));
    }
}
