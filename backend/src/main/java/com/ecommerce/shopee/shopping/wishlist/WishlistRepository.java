package com.ecommerce.shopee.shopping.wishlist;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<Wishlist,Long>{
    
    List<Wishlist> findByUserAccount_Id(Long userId);

    Optional<Wishlist> findByUserAccount_IdAndVariant_Id(
            Long userId,
            Long variantId
    );

    boolean existsByUserAccount_IdAndVariant_Id(
            Long userId,
            Long variantId
    );
    
}
