package com.ecommerce.shopee.shopping.wishlist.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.ecommerce.shopee.shopping.wishlist.Wishlist;
import com.ecommerce.shopee.shopping.wishlist.dto.CreateWishlistRequest;
import com.ecommerce.shopee.shopping.wishlist.dto.WishlistResponse;

@Mapper (componentModel = "spring")
public interface WishlistMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userAccount", ignore = true)
    @Mapping(target = "variant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Wishlist toEntity(CreateWishlistRequest request);

    @Mapping(target = "userId", source = "userAccount.id")
    @Mapping(target = "variantId", source = "variant.id")
    WishlistResponse toResponse(Wishlist wishlist);
}