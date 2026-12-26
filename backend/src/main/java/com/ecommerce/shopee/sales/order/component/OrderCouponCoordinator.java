package com.ecommerce.shopee.sales.order.component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.sales.coupon.entity.Coupon;
import com.ecommerce.shopee.sales.coupon.entity.CouponRedemption;
import com.ecommerce.shopee.sales.coupon.repository.CouponRepository;
import com.ecommerce.shopee.sales.coupon.repository.CouponRedemptionRepository;
import com.ecommerce.shopee.sales.order.entity.Order;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class OrderCouponCoordinator {
    private final CouponRepository couponRepository;
    private final CouponRedemptionRepository couponRedemptionRepository;

    public OrderCouponCoordinator(CouponRepository couponRepository,
            CouponRedemptionRepository couponRedemptionRepository) {
        this.couponRepository = couponRepository;
        this.couponRedemptionRepository = couponRedemptionRepository;
    }

    public void apply(Order order, Long couponId) {
        if (couponId == null) {
            return;
        }
        Coupon coupon = couponRepository.findByIdForUpdate(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + couponId));
        if (couponRedemptionRepository.existsByCoupon_IdAndUser_Id(coupon.getId(), order.getUser().getId())) {
            throw new ResourceConflictException("User has already redeemed coupon: " + coupon.getCode());
        }
        coupon.validateApplicable(order.getSubtotal(), LocalDate.now());
        coupon.incrementUsage();
        order.setCoupon(coupon);
    }

    public void recordRedemption(Order savedOrder) {
        Coupon coupon = savedOrder.getCoupon();
        if (coupon == null) {
            return;
        }
        couponRepository.save(coupon);
        CouponRedemption redemption = CouponRedemption.builder()
                .coupon(coupon)
                .user(savedOrder.getUser())
                .order(savedOrder)
                .redeemedAt(LocalDateTime.now())
                .build();
        couponRedemptionRepository.save(redemption);
    }
}
