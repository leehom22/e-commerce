package com.ecommerce.shopee.sales.shipment;

import java.time.LocalDateTime;

import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import com.ecommerce.shopee.common.exception.ResourceConflictException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table (name = "shipments", indexes = {
        @Index(name = "idx_shipment_order_id", columnList = "order_id"),
        @Index (name = "idx_shipment_tracking_number", columnList = "tracking_number")
})
@Data  
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class Shipment {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "order_id", nullable = false)
    private Order order;

    @Column (nullable = false, length = 100)
    private String carrier;

    @Column(nullable = false, unique = true, length = 150)
    private String trackingNumber;

    @Column(nullable = false, length = 30)
    private ShipmentStatus status;

    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    public void transitionTo(ShipmentStatus nextStatus) {
        if (nextStatus == null) {
            throw new ResourceConflictException("Shipment status is required");
        }
        ShipmentStatus current = status == null ? ShipmentStatus.PENDING : status;
        if (current == nextStatus) {
            return;
        }
        boolean allowed = switch (current) {
            case PENDING -> nextStatus == ShipmentStatus.SHIPPED || nextStatus == ShipmentStatus.FAILED;
            case SHIPPED -> nextStatus == ShipmentStatus.IN_TRANSIT || nextStatus == ShipmentStatus.DELIVERED
                    || nextStatus == ShipmentStatus.FAILED || nextStatus == ShipmentStatus.RETURNED;
            case IN_TRANSIT -> nextStatus == ShipmentStatus.DELIVERED || nextStatus == ShipmentStatus.FAILED
                    || nextStatus == ShipmentStatus.RETURNED;
            case DELIVERED, FAILED -> nextStatus == ShipmentStatus.RETURNED;
            case RETURNED -> false;
        };
        if (!allowed) {
            throw new ResourceConflictException("Invalid shipment status transition from " + current + " to " + nextStatus);
        }
        status = nextStatus;
        if (nextStatus == ShipmentStatus.SHIPPED && shippedAt == null) {
            shippedAt = LocalDateTime.now();
        }
        if (nextStatus == ShipmentStatus.DELIVERED && deliveredAt == null) {
            deliveredAt = LocalDateTime.now();
        }
    }

    @PrePersist 
    void prePersist() {
        if (status == null) status = ShipmentStatus.PENDING;
    }
}
