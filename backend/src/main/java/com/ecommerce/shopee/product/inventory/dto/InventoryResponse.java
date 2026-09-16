package com.ecommerce.shopee.product.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Inventory response")
public class InventoryResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(
            description = "Product variant ID",
            example = "1"
    )
    private Long variantId;

    @Schema(
            description = "Total stock quantity",
            example = "100"
    )
    private Integer stockQuantity;

    @Schema(
            description = "Reserved stock quantity",
            example = "5"
    )
    private Integer reservedQuantity;

    @Schema(
            description = "Last update timestamp"
    )
    private LocalDateTime updatedAt;
}