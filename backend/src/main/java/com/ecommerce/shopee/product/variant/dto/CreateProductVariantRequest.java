package com.ecommerce.shopee.product.variant.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Schema(description = "Request for creating a product variant")
public class CreateProductVariantRequest {
    
    @NotNull 
    @Schema(
        description = "Product ID",
        example = "1",
        requiredMode = RequiredMode.REQUIRED
    )
    private Long productId;

    @NotBlank 
    @Schema(
        description = "Stock keeping unit",
        example = "KB-BLK-RGB-001",
        requiredMode = RequiredMode.REQUIRED
    )
    private String sku; 

    @NotBlank 
    @Schema(
        description = "Stock's color",
        example = "red",
        requiredMode = RequiredMode.REQUIRED
    )
    private String color; 

    @NotNull 
    @DecimalMin(value = "0.0")
    @Schema(
        description = "Variant price",
        example = "299.90",
        requiredMode = RequiredMode.REQUIRED
    )
    private BigDecimal price;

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
