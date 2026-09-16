package com.ecommerce.shopee.product.variant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Product variant response")
public class ProductVariantResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(
            description = "Product ID",
            example = "1"
    )
    private Long productId;

    @Schema(
            description = "Stock keeping unit",
            example = "KB-BLK-RGB-001"
    )
    private String sku;

    @Schema(
            description = "Variant price",
            example = "299.90"
    )
    private BigDecimal price;

    @Schema(example = "Black")
    private String color;

    @Schema(example = "Full Size")
    private String size;

    @Schema(example = "0.85")
    private BigDecimal weight;

    @Schema(example = "ACTIVE")
    private String status;
}