package com.ecommerce.shopee.shopping.cartItem;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository 
        extends JpaRepository<CartItem,Long> {
    
            List<CartItem> findByCart_Id(Long cartId);

            Optional<CartItem> findByCart_IdAndVariant_Id(
                Long cartId, 
                Long variantId
            );

            boolean existsByCart_Id(Long cartId);
}
