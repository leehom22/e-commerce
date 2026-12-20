package com.ecommerce.shopee.product.inventory;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long>{
    Optional<Inventory> findByVariant_Id(Long variantId);

    boolean existsByVariant_Id(Long variantId);

    @Modifying
    @Query("UPDATE Inventory i SET i.stockQuantity = i.stockQuantity - :quantity, " +
           "i.updatedAt = :updatedAt, i.version = i.version + 1 " +
           "WHERE i.variant.id = :variantId AND (i.stockQuantity - i.reservedQuantity) >= :quantity")
    int deductStock(
            @Param("variantId") Long variantId,
            @Param("quantity") Integer quantity,
            @Param("updatedAt") LocalDateTime updatedAt);

    @Modifying
    @Query("UPDATE Inventory i SET i.stockQuantity = i.stockQuantity + :quantity, " +
           "i.updatedAt = :updatedAt, i.version = i.version + 1 " +
           "WHERE i.variant.id = :variantId")
    int restoreStock(
            @Param("variantId") Long variantId,
            @Param("quantity") Integer quantity,
            @Param("updatedAt") LocalDateTime updatedAt);
}
