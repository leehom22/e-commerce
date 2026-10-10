package com.ecommerce.shopee.shopping.wishlist.service;

import java.util.List;

import com.ecommerce.shopee.shopping.wishlist.dto.CreateWishlistRequest;
import com.ecommerce.shopee.shopping.wishlist.dto.WishlistResponse;

public interface WishlistService {

    WishlistResponse addToWishlist(
            CreateWishlistRequest request
    );

    List<WishlistResponse> getWishlistByUserId(Long userId);

    void removeFromWishlist(Long wishlistId);
}