package com.ecommerce.shopee.shopping.cartItem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.shopping.cartItem.CartItem;
import com.ecommerce.shopee.shopping.cartItem.dto.CartItemResponse;
import com.ecommerce.shopee.shopping.cartItem.dto.CreateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.dto.UpdateCartItemRequest;

@Mapper(componentModel = "spring")
public interface CartItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cart", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CartItem toEntity(CreateCartItemRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cart", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateCartItemRequest request,
            @MappingTarget CartItem cartItem
    );

    @Mapping(target = "cartId", source = "cart.id")
    @Mapping(target = "variantId", source = "variant.id")
    CartItemResponse toResponse(CartItem cartItem);

}
