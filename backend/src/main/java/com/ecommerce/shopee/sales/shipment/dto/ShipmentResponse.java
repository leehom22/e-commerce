package com.ecommerce.shopee.sales.shipment.dto;

import java.time.LocalDateTime;

public record ShipmentResponse(
        Long id, 
        Long orderId, 
        String carrier, 
        String trackingNumber,
        ShipmentStatus status, 
        LocalDateTime shippedAt, 
        LocalDateTime deliveredAt
) {}
