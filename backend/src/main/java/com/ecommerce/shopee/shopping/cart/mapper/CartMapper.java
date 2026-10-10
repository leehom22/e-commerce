package com.ecommerce.shopee.shopping.cart.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.shopping.cart.Cart;
import com.ecommerce.shopee.shopping.cart.dto.CartResponse;
import com.ecommerce.shopee.shopping.cart.dto.CreateCartRequest;

@Mapper(componentModel = "spring")
public interface CartMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userAccount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Cart toEntity(CreateCartRequest request);


    @Mapping(target = "userId", source = "userAccount.id")
    CartResponse toResponse(Cart cart);
}
