package com.ecommerce.shopee.shopping.cartItem.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data 
@Schema(description = "Cart item response")
public class CartItemResponse {
    
    @Schema(example = "1")
    private Long id;

    @Schema(example = "1")
    private Long cartId;

    @Schema(example = "10")
    private Long variantId;

    @Schema(example = "2")
    private Integer quantity;

    @Schema(example = "2026-09-23T20:00:00")
    private LocalDateTime createdAt;

    @Schema(example = "2026-09-23T20:30:00")
    private LocalDateTime updatedAt;
}
