package com.ecommerce.shopee.product.variant;

import java.math.BigDecimal;

import com.ecommerce.shopee.product.Product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table(
    name = "product_variants",
    uniqueConstraints = @UniqueConstraint(name = "uk_product_variant_sku",columnNames = "sku")
)
@Data
@NoArgsConstructor 
@AllArgsConstructor 
public class ProductVariant {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column (nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    private String color;

    private String size;

    @Column(precision = 10, scale = 3)
    private BigDecimal weight;

    @Column(nullable = false, length = 30)
    private String status;
}
