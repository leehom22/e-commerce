package com.ecommerce.shopee.sales.coupon.entity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.ResourceConflictException;

class CouponTest {

    @Test
    void validateApplicablePassesWhenAllInvariantsMet() {
        Coupon coupon = activeCoupon(new BigDecimal("50.00"), 10, 2);

        assertDoesNotThrow(() -> coupon.validateApplicable(new BigDecimal("50.00"), LocalDate.now()));
    }

    @Test
    void validateApplicableRejectsInactiveCoupon() {
        Coupon coupon = activeCoupon(new BigDecimal("50.00"), 10, 0);
        coupon.setStatus(CouponStatus.INACTIVE);

        assertThrows(ResourceConflictException.class,
                () -> coupon.validateApplicable(new BigDecimal("100.00"), LocalDate.now()));
    }

    @Test
    void validateApplicableRejectsExpiredOrFutureCoupon() {
        Coupon coupon = activeCoupon(new BigDecimal("50.00"), 10, 0);

        assertThrows(ResourceConflictException.class,
                () -> coupon.validateApplicable(new BigDecimal("100.00"), coupon.getStartDate().minusDays(1)));
        assertThrows(ResourceConflictException.class,
                () -> coupon.validateApplicable(new BigDecimal("100.00"), coupon.getEndDate().plusDays(1)));
    }

    @Test
    void validateApplicableRejectsBelowMinOrderAmount() {
        Coupon coupon = activeCoupon(new BigDecimal("50.00"), 10, 0);

        assertThrows(ResourceConflictException.class,
                () -> coupon.validateApplicable(new BigDecimal("49.99"), LocalDate.now()));
    }

    @Test
    void validateApplicableRejectsWhenUsageLimitReached() {
        Coupon coupon = activeCoupon(new BigDecimal("50.00"), 5, 5);

        assertThrows(ResourceConflictException.class,
                () -> coupon.validateApplicable(new BigDecimal("100.00"), LocalDate.now()));
    }

    @Test
    void incrementUsageIncrementsCountAndEnforcesLimit() {
        Coupon coupon = activeCoupon(BigDecimal.ZERO, 2, null);

        coupon.incrementUsage();
        assertEquals(1, coupon.getUsedCount());

        coupon.incrementUsage();
        assertEquals(2, coupon.getUsedCount());

        assertThrows(ResourceConflictException.class, coupon::incrementUsage);
    }

    private Coupon activeCoupon(BigDecimal minOrderAmount, Integer usageLimit, Integer usedCount) {
        LocalDate today = LocalDate.now();
        return Coupon.builder()
                .id(1L)
                .code("SAVE10")
                .discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("10.00"))
                .minOrderAmount(minOrderAmount)
                .startDate(today.minusDays(1))
                .endDate(today.plusDays(1))
                .usageLimit(usageLimit)
                .usedCount(usedCount)
                .status(CouponStatus.ACTIVE)
                .build();
    }
}
