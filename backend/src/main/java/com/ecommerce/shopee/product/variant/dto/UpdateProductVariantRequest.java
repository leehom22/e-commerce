package com.ecommerce.shopee.product.variant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for updating a product variant")
public class UpdateProductVariantRequest {

    @NotNull
    @Schema(
            description = "Product ID",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long productId;

    @NotBlank
    @Schema(
            description = "Stock keeping unit",
            example = "KB-BLK-RGB-001"
    )
    private String sku;

    @NotNull
    @DecimalMin(value = "0.0")
    @Schema(
            description = "Variant price",
            example = "329.90"
    )
    private BigDecimal price;

    @Schema(
            description = "Variant color",
            example = "Black"
    )
    private String color;

    @Schema(
            description = "Variant size",
            example = "Full Size"
    )
    private String size;

    @DecimalMin(value = "0.0")
    @Schema(
            description = "Variant weight",
            example = "0.85"
    )
    private BigDecimal weight;

    @NotBlank
    @Schema(
            description = "Variant status",
            example = "ACTIVE"
    )
    private String status;
}