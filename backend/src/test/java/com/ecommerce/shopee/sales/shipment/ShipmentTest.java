package com.ecommerce.shopee.sales.shipment;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

class ShipmentTest {
    @Test
    void deliveryPreservesTimestampsWhenRepeated() {
        Shipment shipment = Shipment.builder().status(ShipmentStatus.PENDING).build();
        shipment.transitionTo(ShipmentStatus.SHIPPED);
        var shippedAt = shipment.getShippedAt();
        shipment.transitionTo(ShipmentStatus.IN_TRANSIT);
        shipment.transitionTo(ShipmentStatus.DELIVERED);
        var deliveredAt = shipment.getDeliveredAt();
        shipment.transitionTo(ShipmentStatus.DELIVERED);

        assertNotNull(shippedAt);
        assertNotNull(deliveredAt);
        assertEquals(shippedAt, shipment.getShippedAt());
        assertEquals(deliveredAt, shipment.getDeliveredAt());
    }

    @Test
    void invalidTransitionLeavesStatusAndTimestampsUntouched() {
        Shipment shipment = Shipment.builder().status(ShipmentStatus.PENDING).build();
        assertThrows(ResourceConflictException.class, () -> shipment.transitionTo(ShipmentStatus.DELIVERED));
        assertEquals(ShipmentStatus.PENDING, shipment.getStatus());
        assertNull(shipment.getDeliveredAt());
        assertThrows(ResourceConflictException.class, () -> shipment.transitionTo(null));
    }

    @Test
    void returnedShipmentCannotBeReopened() {
        Shipment shipment = Shipment.builder().status(ShipmentStatus.RETURNED).build();
        assertThrows(ResourceConflictException.class, () -> shipment.transitionTo(ShipmentStatus.SHIPPED));
        assertEquals(ShipmentStatus.RETURNED, shipment.getStatus());
    }
}
