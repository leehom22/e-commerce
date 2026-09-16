package com.ecommerce.shopee.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Schema(description = "Request for creating a new product")
public class CreateProductRequest {

    @NotNull 
    @Schema (
        description = "Category ID",
        example = "1",
        requiredMode = RequiredMode.REQUIRED
    )
    private Long categoryId;

    @Schema(
        description = "Seller ID",
        example = "10"
    )
    private Long sellerId;

    @NotBlank 
    @Size(
        max = 255
    )
    @Schema(
        description = "Product name",
        example = "Wireless Mechanical Keyboard",
        requiredMode = RequiredMode.REQUIRED
    )
    private String name;

    @Schema(
        description = "Product description",
        example = "RGB wireless mechanical keyboard with hot-swapple switches"
    )
    private String description;

    @Size(max = 255)
    @Schema(
        description = "Product brand",
        example = "Keychron"
    )
    private String brand;

    @NotBlank 
    @Schema(
        description = "Product status",
        example = "ACTIVE",
        allowableValues = {
            "ACTIVE",
            "INACTIVE",
            "DRAFT",
            "ARCHIVED"
        },
        requiredMode = RequiredMode.REQUIRED
    )
    private String status;
}
