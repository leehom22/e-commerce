package com.ecommerce.shopee.product.image;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findByProduct_IdOrderByDisplayOrderAsc(Long productId);

    List<ProductImage> findByProduct_IdInOrderByProduct_IdAscDisplayOrderAsc(Collection<Long> productIds);
}
