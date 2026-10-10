package com.ecommerce.shopee.sales.coupon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.ecommerce.shopee.sales.coupon.entity.CouponStatus;
import com.ecommerce.shopee.sales.coupon.entity.DiscountType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class CouponResponse {
    Long id;
    String code;
    DiscountType discountType;
    BigDecimal discountValue;
    BigDecimal minOrderAmount;
    LocalDate startDate;
    LocalDate endDate;
    Integer usageLimit;
    Integer usedCount;
    CouponStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
