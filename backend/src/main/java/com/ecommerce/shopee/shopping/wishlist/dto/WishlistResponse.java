package com.ecommerce.shopee.shopping.wishlist.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data 
@Schema(description = "Wishlist response")
public class WishlistResponse {
    
    @Schema(example = "1")
    private Long id;

    @Schema(example = "1")
    private Long userId;

    @Schema(example = "10")
    private Long variantId;

    @Schema(example = "2026-09-23T21:00:00")
    private LocalDateTime createdAt;
    
}
