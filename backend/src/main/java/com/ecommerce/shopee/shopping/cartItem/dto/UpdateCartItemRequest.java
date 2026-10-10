package com.ecommerce.shopee.shopping.cartItem.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
@Schema(description = "Request to update cart item quantity")
public class UpdateCartItemRequest {
    @NotNull 
    @Min(value = 1, message = "Quantity must be at least 1")
    @Schema(
        description = "New quantity",
        example = "5"
    )
    private Integer quantity;
}
