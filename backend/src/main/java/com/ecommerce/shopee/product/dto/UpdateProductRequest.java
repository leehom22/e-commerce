package com.ecommerce.shopee.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request for updating an existing product")
public class UpdateProductRequest {

    @NotNull
    @Schema(
            description = "Category ID",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long categoryId;

    @Schema(
            description = "Seller ID",
            example = "10"
    )
    private Long sellerId;

    @NotBlank
    @Size(max = 255)
    @Schema(
            description = "Product name",
            example = "Wireless Mechanical Keyboard Pro",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @Schema(
            description = "Product description",
            example = "Updated RGB wireless mechanical keyboard"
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
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String status;
}