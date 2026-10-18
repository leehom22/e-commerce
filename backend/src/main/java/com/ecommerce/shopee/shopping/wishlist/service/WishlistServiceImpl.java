package com.ecommerce.shopee.shopping.wishlist.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.shopping.wishlist.Wishlist;
import com.ecommerce.shopee.shopping.wishlist.WishlistRepository;
import com.ecommerce.shopee.shopping.wishlist.dto.CreateWishlistRequest;
import com.ecommerce.shopee.shopping.wishlist.dto.WishlistResponse;
import com.ecommerce.shopee.shopping.wishlist.mapper.WishlistMapper;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserAccountRepository userAccountRepository;
    private final ProductVariantRepository variantRepository;
    private final WishlistMapper wishlistMapper;

    public WishlistServiceImpl(
            WishlistRepository wishlistRepository,
            UserAccountRepository userAccountRepository,
            ProductVariantRepository variantRepository,
            WishlistMapper wishlistMapper) {
        this.wishlistRepository = wishlistRepository;
        this.userAccountRepository = userAccountRepository;
        this.variantRepository = variantRepository;
        this.wishlistMapper = wishlistMapper;
    }

    @Override
    public WishlistResponse addToWishlist(CreateWishlistRequest request) {

        Long userId = request.getUserId();
        Long variantId = request.getVariantId();

        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found with id: " + userId
                        ));

        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product variant not found with id: " + variantId
                        ));

        if (wishlistRepository.existsByUserAccount_IdAndVariant_Id(
                userId, variantId)) {
            throw new ResourceConflictException(
                    "Variant is already in the user's wishlist"
            );
        }

        Wishlist wishlist = wishlistMapper.toEntity(request);
        wishlist.setUserAccount(userAccount);
        wishlist.setVariant(variant);

        Wishlist savedWishlist = wishlistRepository.save(wishlist);

        return wishlistMapper.toResponse(savedWishlist);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistResponse> getWishlistByUserId(Long userId) {

        return wishlistRepository.findByUserAccount_Id(userId)
                .stream()
                .map(wishlistMapper::toResponse)
                .toList();
    }

    @Override
    public void removeFromWishlist(Long wishlistId) {

        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Wishlist item not found with id: " + wishlistId
                        ));

        wishlistRepository.delete(wishlist);
    }
}