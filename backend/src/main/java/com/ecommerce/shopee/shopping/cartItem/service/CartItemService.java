package com.ecommerce.shopee.shopping.cartItem.service;

import java.util.List;

import com.ecommerce.shopee.shopping.cartItem.dto.CartItemResponse;
import com.ecommerce.shopee.shopping.cartItem.dto.CreateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.dto.UpdateCartItemRequest;

public interface CartItemService {
    CartItemResponse addItem(
            Long cartId,
            CreateCartItemRequest request
    );

    List<CartItemResponse> getCartItems(Long cartId);

    CartItemResponse getCartItemById(Long id);

    CartItemResponse updateCartItem(
            Long id,
            UpdateCartItemRequest request
    );

    void deleteCartItem(Long id);
}
