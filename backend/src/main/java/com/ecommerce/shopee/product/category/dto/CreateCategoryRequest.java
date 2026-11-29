package com.ecommerce.shopee.product.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request for creating a new category")
public class CreateCategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must not exceed 100 characters")
    @Schema(
        description = "Name of the category",
        example = "Electronics"
    )
    private String categoryName;

    @Schema(
        description = "Optional parent category ID for nested categories",
        example = "1"
    )
    private Long parentId;

    @Size(max = 120, message = "Slug must not exceed 120 characters")
    @Schema(
        description = "URL-friendly unique slug. If omitted, it will be auto-generated from categoryName",
        example = "electronics"
    )
    private String slug;
}
