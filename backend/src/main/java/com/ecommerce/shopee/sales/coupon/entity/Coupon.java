package com.ecommerce.shopee.sales.coupon.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.ecommerce.shopee.common.exception.ResourceConflictException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity 
@Table(name = "coupons")
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class Coupon {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DiscountType discountType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal minOrderAmount;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private Integer usageLimit;

    @Column(nullable = false)
    private Integer usedCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CouponStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist 
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (usedCount == null) {
            usedCount = 0;
        }
        if (status == null) {
            status = CouponStatus.ACTIVE;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void validateApplicable(BigDecimal orderSubtotal, LocalDate currentDate) {
        if (status != CouponStatus.ACTIVE) {
            throw new ResourceConflictException("Coupon is not active: " + code);
        }
        if (currentDate.isBefore(startDate) || currentDate.isAfter(endDate)) {
            throw new ResourceConflictException("Coupon is expired or not yet valid: " + code);
        }
        if (minOrderAmount != null && (orderSubtotal == null || orderSubtotal.compareTo(minOrderAmount) < 0)) {
            throw new ResourceConflictException("Order subtotal does not meet minimum spend for coupon: " + code);
        }
        int currentUsed = usedCount == null ? 0 : usedCount;
        if (usageLimit != null && currentUsed >= usageLimit) {
            throw new ResourceConflictException("Coupon usage limit reached: " + code);
        }
    }

    public void incrementUsage() {
        int currentUsed = usedCount == null ? 0 : usedCount;
        if (usageLimit != null && currentUsed >= usageLimit) {
            throw new ResourceConflictException("Coupon usage limit reached: " + code);
        }
        usedCount = currentUsed + 1;
    }
}
