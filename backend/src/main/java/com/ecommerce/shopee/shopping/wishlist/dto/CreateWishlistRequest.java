package com.ecommerce.shopee.shopping.wishlist.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/*
    userId, variantId
*/
@Data 
@Schema(description = "Request to add a variant to wishlist")
public class CreateWishlistRequest {
    
    @NotNull(message = "User ID is required")
    @Schema(
        description = "User ID",
        example = "1"
    )
    private Long userId;

    @NotNull(message = "Variant ID is required")
    @Schema(
        description = "Product variant ID",
        example ="10"
    )
    private Long variantId;
}
