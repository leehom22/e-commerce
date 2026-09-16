package com.ecommerce.shopee.product.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Category response")
public class CategoryResponse {

    @Schema(
        description = "Unique category ID",
        example = "1"
    )
    private Long categoryId;

    @Schema(
        description = "Category name",
        example = "Electronics"
    )
    private String categoryName;
}