package com.ecommerce.shopee.shopping.cartItem.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.shopping.cart.Cart;
import com.ecommerce.shopee.shopping.cart.CartRepository;
import com.ecommerce.shopee.shopping.cartItem.CartItem;
import com.ecommerce.shopee.shopping.cartItem.CartItemRepository;
import com.ecommerce.shopee.shopping.cartItem.dto.CartItemResponse;
import com.ecommerce.shopee.shopping.cartItem.dto.CreateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.dto.UpdateCartItemRequest;
import com.ecommerce.shopee.shopping.cartItem.mapper.CartItemMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;

@Service
@Transactional 
public class CartItemServiceImpl implements CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository variantRepository;
    private final CartItemMapper cartItemMapper;

    public CartItemServiceImpl(
            CartItemRepository cartItemRepository,
            CartRepository cartRepository,
            ProductVariantRepository variantRepository,
            CartItemMapper cartItemMapper) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.variantRepository = variantRepository;
        this.cartItemMapper = cartItemMapper;
    }

    @Override 
    public CartItemResponse addItem(
        Long cartId,
        CreateCartItemRequest request
    ) {

        Cart cart = cartRepository.findById(cartId)
                        .orElseThrow(() -> 
                            new ResourceNotFoundException(
                                "Cart not found with id: "+cartId
                            )            
                    );
        
        ProductVariant variant = variantRepository.findById(
                request.getVariantId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Product variant not found with id: "
                                + request.getVariantId()
        ));

        // If the variant is already in the cart,
        // increase its quantity.
        var existingItem = cartItemRepository.findByCart_IdAndVariant_Id(cartId, request.getVariantId());

        if (existingItem.isPresent()) {

            CartItem cartItem = existingItem.get();

            cartItem.setQuantity(
                    cartItem.getQuantity() + request.getQuantity()
            );

            return cartItemMapper.toResponse(
                    cartItemRepository.save(cartItem)
            );
        }

        CartItem cartItem = cartItemMapper.toEntity(request);

        cartItem.setCart(cart);
        cartItem.setVariant(variant);

        CartItem savedItem = cartItemRepository.save(cartItem);

        return cartItemMapper.toResponse(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItemResponse> getCartItems(Long cartId) {

        if (!cartRepository.existsById(cartId)) {
            throw new ResourceNotFoundException(
                    "Cart not found with id: " + cartId
            );
        }

        return cartItemRepository.findByCart_Id(cartId)
                .stream()
                .map(cartItemMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CartItemResponse getCartItemById(Long id) {

        CartItem cartItem = cartItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with id: " + id
                        ));

        return cartItemMapper.toResponse(cartItem);
    }

    @Override
    public CartItemResponse updateCartItem(
            Long id,
            UpdateCartItemRequest request) {

        CartItem cartItem = cartItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with id: " + id
                        ));

        cartItemMapper.updateEntity(request, cartItem);

        return cartItemMapper.toResponse(
                cartItemRepository.save(cartItem)
        );
    }

    @Override
    public void deleteCartItem(Long id) {

        CartItem cartItem = cartItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with id: " + id
                        ));

        cartItemRepository.delete(cartItem);
    }
}
