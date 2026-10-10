package com.ecommerce.shopee.sales.coupon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ecommerce.shopee.sales.coupon.entity.CouponStatus;
import com.ecommerce.shopee.sales.coupon.entity.DiscountType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class CouponRequest {
    @NotBlank 
    private String code; 

    @NotNull 
    private DiscountType discountType;

    @NotNull
    @DecimalMin (value = "0.0")
    private BigDecimal discountValue;

    @NotNull 
    @DecimalMin("0.00") 
    private BigDecimal minOrderAmount;

    @NotNull 
    private LocalDate startDate;

    @NotNull 
    private LocalDate endDate;

    @Min(1) 
    private Integer usageLimit;
    
    @NotNull 
    private CouponStatus status;

}
