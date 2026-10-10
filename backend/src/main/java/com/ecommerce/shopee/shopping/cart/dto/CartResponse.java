package com.ecommerce.shopee.shopping.cart.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data 
@Schema(description = "Shopping cart response")
public class CartResponse {
    
    @Schema(example = "1")
    private Long id;

    @Schema(example = "10")
    private Long userId;

    @Schema(example = "2026-09-23T20:00:00")
    private LocalDateTime createdAt;

    @Schema(example = "2026-09-23T20:30:00")
    private LocalDateTime updatedAt;


}
