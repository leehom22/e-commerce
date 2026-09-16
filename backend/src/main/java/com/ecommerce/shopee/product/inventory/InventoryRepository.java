package com.ecommerce.shopee.product.inventory;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long>{
    Optional<Inventory> findByVariant_Id(Long variantId);

    boolean existsByVariant_Id(Long variantId);
}
