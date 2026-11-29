package com.ecommerce.shopee.sales.coupon.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.sales.coupon.entity.CouponRedemption;

public interface CouponRedemptionRepository extends JpaRepository<CouponRedemption, Long> {
    boolean existsByCoupon_IdAndUser_Id(Long couponId, Long userId);
    Optional<CouponRedemption> findByCoupon_IdAndUser_Id(Long couponId, Long userId);
    List<CouponRedemption> findByUser_Id(Long userId);
    List<CouponRedemption> findByCoupon_Id(Long couponId);
    Optional<CouponRedemption> findByOrder_Id(Long orderId);
}
