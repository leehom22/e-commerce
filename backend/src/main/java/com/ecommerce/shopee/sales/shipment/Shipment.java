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

    @PrePersist 
    void prePersist() {
        if (status == null) status = ShipmentStatus.PENDING;
    }
}
