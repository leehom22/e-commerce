package com.ecommerce.shopee.product;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"category"})
    Optional<Product> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByCategory_CategoryId(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByCategory_CategoryIdAndStatus(Long categoryId, String status, Pageable pageable);

    @EntityGraph(attributePaths = {"category"})
    Page<Product> findBySellerId(Long sellerId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"category"})
    Page<Product> findByStatus(String status, Pageable pageable);

    boolean existsByCategory_CategoryId(Long categoryId); 

    // Unpaged versions for backward compatibility
    List<Product> findByCategory_CategoryId(Long categoryId);
    List<Product> findByCategory_CategoryIdAndStatus(Long categoryId, String status);
    List<Product> findBySellerId(Long sellerId);
    List<Product> findByStatus(String status);
}
