package com.ecommerce.shopee.product.inventory;

import java.time.LocalDateTime;

import com.ecommerce.shopee.product.variant.ProductVariant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table(
    name = "inventory",
    uniqueConstraints = @UniqueConstraint(name = "uk_inventory_variant_id",columnNames = "variant_id")
)
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class Inventory {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false, unique = true)
    private ProductVariant variant;

    @Column(name = "stock_quantity",nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "reserved_quantity",nullable = false)
    private Integer reservedQuantity = 0;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version 
    private Long version;

    @PrePersist 
    @PreUpdate 
    protected void updateTimestamp(){
        updatedAt = LocalDateTime.now();
    }
}
