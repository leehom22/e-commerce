package com.ecommerce.shopee.product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory_CategoryId(Long CategoryId);

    List<Product> findBySellerId(Long sellerId);
    
    List<Product> findByStatus(String status);

    boolean existsByCategory_CategoryId(Long categoryId); 
}
