package com.ecommerce.shopee.shopping.cart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.shopping.cart.Cart;
import com.ecommerce.shopee.shopping.cart.CartRepository;
import com.ecommerce.shopee.shopping.cart.dto.CartResponse;
import com.ecommerce.shopee.shopping.cart.dto.CreateCartRequest;
import com.ecommerce.shopee.shopping.cart.mapper.CartMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserAccountRepository userAccountRepository;
    private final CartMapper cartMapper;

    public CartServiceImpl(
            CartRepository cartRepository,
            UserAccountRepository userAccountRepository,
            CartMapper cartMapper) {
        this.cartRepository = cartRepository;
        this.userAccountRepository = userAccountRepository;
        this.cartMapper = cartMapper;
    }

    @Override
    public CartResponse createCart(String email) {

        log.debug("=========================== Creating cart for user with email: {}", email);

        UserAccount userAccount = userAccountRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        ));

        Cart cart = new Cart();
        cart.setUserAccount(userAccount);

        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCartById(Long cartId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found with id: " + cartId
                        ));

        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCartByUserId(Long userId) {

        Cart cart = cartRepository.findByUserAccount_Id(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found for user id: " + userId
                        ));

        return cartMapper.toResponse(cart);
    }

    @Override
    public void deleteCart(Long cartId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found with id: " + cartId
                        ));

        cartRepository.delete(cart);
    }
}