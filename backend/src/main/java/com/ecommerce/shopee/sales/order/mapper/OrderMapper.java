package com.ecommerce.shopee.sales.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.entity.Order;
import com.ecommerce.shopee.sales.orderItem.mapper.OrderItemMapper;

@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "coupon", ignore = true)
    @Mapping(target = "receiverName", ignore = true)
    @Mapping(target = "phone", ignore = true)
    @Mapping(target = "addressLine1", ignore = true)
    @Mapping(target = "addressLine2", ignore = true)
    @Mapping(target = "city", ignore = true)
    @Mapping(target = "postcode", ignore = true)
    Order toEntity(CreateOrderRequest request);

    // Entity -> Response
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "addressId", source = "address.id")
    @Mapping(target = "couponId", source = "coupon.id")
    OrderResponse toResponse(Order entity);
}
