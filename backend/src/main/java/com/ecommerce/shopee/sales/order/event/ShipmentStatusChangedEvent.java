package com.ecommerce.shopee.sales.order.event;

import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

public record ShipmentStatusChangedEvent(
        Long orderId,
        ShipmentStatus previousStatus,
        ShipmentStatus newStatus) {
}
