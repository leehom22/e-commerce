package com.ecommerce.shopee.product.variant;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductVariantRepository extends JpaRepository<ProductVariant,Long>{
    @EntityGraph(attributePaths = {"product"})
    List<ProductVariant> findWithProductByIdIn(Collection<Long> ids);

    List<ProductVariant> findByProduct_Id(Long productId);
    Optional<ProductVariant> findBySku(String sku);
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, Long id);
}
