package com.ecommerce.shopee.product.image.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Schema(description = "Request for creating a product image")
public class CreateProductImageRequest {
    
    @NotNull 
    @Schema(
        description = "Product ID",
        example = "1",
        requiredMode = RequiredMode.REQUIRED
    )
    private Long productId;

    @NotBlank 
    @Schema(
        description = "Product image URL",
        example = "https://example.com/images/keyboard.jpg",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String imageUrl;

    @NotNull
    @Schema(
        description = "Display order",
        example = "1"
    )
    private Integer displayOrder;
}
