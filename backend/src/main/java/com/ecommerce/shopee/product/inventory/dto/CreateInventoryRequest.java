package com.ecommerce.shopee.product.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Schema(description = "Request for creating inventory")
public class CreateInventoryRequest {
    
    @NotNull
    @Schema(
            description = "Product variant ID",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long variantId;

    @NotNull 
    @PositiveOrZero 
    @Schema(
        description = "Total stock quantity",
        example = "100",
        minimum = "0"
    )
    private Integer stockQuantity;

    @NotNull 
    @PositiveOrZero 
    @Schema(
        description = "Reserved stock quantity",
        example = "5",
        minimum = "0"
    )
    private Integer reservedQuantity;
}
