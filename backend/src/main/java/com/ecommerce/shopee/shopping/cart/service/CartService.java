package com.ecommerce.shopee.shopping.cart.service;

import com.ecommerce.shopee.shopping.cart.dto.CartResponse;

public interface CartService {
    CartResponse createCart(String email);

    CartResponse getCartById(Long  cartId);

    CartResponse getCartByUserId(Long userId);

    void deleteCart(Long cartId);
}
