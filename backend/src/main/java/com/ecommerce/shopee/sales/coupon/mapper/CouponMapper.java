package com.ecommerce.shopee.sales.coupon.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.sales.coupon.dto.CouponRequest;
import com.ecommerce.shopee.sales.coupon.dto.CouponResponse;
import com.ecommerce.shopee.sales.coupon.entity.Coupon;

@Mapper(componentModel = "spring")
public interface CouponMapper {
    @Mapping (target = "id", ignore = true)
    @Mapping (target = "usedCount", ignore = true)
    @Mapping (target = "createdAt", ignore = true)
    @Mapping (target = "updatedAt", ignore = true)
    Coupon toEntity(CouponRequest coupon);

    CouponResponse toResponse(Coupon coupon);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usedCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(CouponRequest request, @MappingTarget Coupon entity);
}
