package com.ecommerce.shopee.product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory_CategoryId(Long categoryId);

    List<Product> findByCategory_CategoryIdAndStatus(Long categoryId, String status);

    List<Product> findBySellerId(Long sellerId);
    
    List<Product> findByStatus(String status);

    boolean existsByCategory_CategoryId(Long categoryId); 
}
