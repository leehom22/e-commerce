package com.ecommerce.shopee.product.image.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Product image response")
public class ProductImageResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(
            description = "Product ID",
            example = "1"
    )
    private Long productId;

    @Schema(
            description = "Product image URL",
            example = "https://example.com/images/keyboard.jpg"
    )
    private String imageUrl;

    @Schema(
            description = "Display order",
            example = "1"
    )
    private Integer displayOrder;
}