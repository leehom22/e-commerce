package com.ecommerce.shopee.sales.orderItem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.sales.orderItem.dto.OrderItemRequest;
import com.ecommerce.shopee.sales.orderItem.dto.OrderItemResponse;
import com.ecommerce.shopee.sales.orderItem.entity.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "productName", ignore = true)
    @Mapping(target = "variantName", ignore = true)
    @Mapping(target = "sku", ignore = true)
    @Mapping(target = "imageUrl", ignore = true)
    @Mapping(target = "sellerId", ignore = true)
    OrderItem toEntity(OrderItemRequest request);

    @Mapping(target = "variantId", source = "variant.id")
    OrderItemResponse toResponse(OrderItem entity);
    
}
