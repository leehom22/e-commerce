package com.ecommerce.shopee.sales.coupon.service;

import java.util.List;

import com.ecommerce.shopee.sales.coupon.dto.CouponRequest;
import com.ecommerce.shopee.sales.coupon.dto.CouponResponse;

public interface CouponService {
    CouponResponse create(CouponRequest request);
    CouponResponse getById(Long id);
    CouponResponse getByCode(String code);
    List<CouponResponse> getAll();
    CouponResponse update(Long id, CouponRequest request);
    void delete(Long id);
}
