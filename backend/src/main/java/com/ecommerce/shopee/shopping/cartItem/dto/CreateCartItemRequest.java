package com.ecommerce.shopee.shopping.cartItem.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request to add a product variant to a cart")
public class CreateCartItemRequest {
    @NotNull(message = "Variant ID is required")
    @Schema(description = "Product variant ID", example = "1")
    private Long variantId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Schema(description = "Quantity of the variant", example = "2")
    private Integer quantity;
}
