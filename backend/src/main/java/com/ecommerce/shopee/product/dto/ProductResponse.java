package com.ecommerce.shopee.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Product response")
public class ProductResponse {

    @Schema(
            description = "Product ID",
            example = "1"
    )
    private Long id;

    @Schema(
            description = "Category ID",
            example = "1"
    )
    private Long categoryId;

    @Schema(
            description = "Seller ID",
            example = "10"
    )
    private Long sellerId;

    @Schema(
            description = "Product name",
            example = "Wireless Mechanical Keyboard"
    )
    private String name;

    @Schema(
            description = "Product description",
            example = "RGB wireless mechanical keyboard"
    )
    private String description;

    @Schema(
            description = "Product brand",
            example = "Keychron"
    )
    private String brand;

    @Schema(
            description = "Product status",
            example = "ACTIVE"
    )
    private String status;

    @Schema(
            description = "Product creation timestamp"
    )
    private LocalDateTime createdAt;

    @Schema(
            description = "Product last update timestamp"
    )
    private LocalDateTime updatedAt;
}