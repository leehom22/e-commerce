package com.ecommerce.shopee.product.category;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.product.category.dto.CategoryResponse;
import com.ecommerce.shopee.product.category.dto.CreateCategoryRequest;
import com.ecommerce.shopee.product.category.dto.UpdateCategoryRequest;
import com.ecommerce.shopee.product.category.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/public")
@Tag(
    name = "Categories",
    description = "Endpoints for managing product categories"
)
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(
        summary = "Get all categories",
        description = "Retrieves a list of all product categories"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Categories retrieved successfully"
    )
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {

        return ResponseEntity.ok(
            categoryService.getAllCategories()
        );
    }

    @Operation(
        summary = "Get category by ID",
        description = "Retrieves a category using its unique ID"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Category found"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Category not found"
        )
    })
    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(

        @Parameter(
            description = "Unique category ID",
            example = "1",
            required = true
        )
        @PathVariable Long categoryId
    ) {

        return ResponseEntity.ok(
            categoryService.getCategoryById(categoryId)
        );
    }

    @Operation(
        summary = "Create a new category",
        description = "Creates a new product category"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Category created successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid category data"
        )
    })
    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryResponse> createCategory(
        @Valid @RequestBody CreateCategoryRequest request,
        @AuthenticationPrincipal UserAccount currentUser
    ) {

        CategoryResponse response =
                categoryService.createCategory(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
        summary = "Update a category",
        description = "Updates an existing product category"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Category updated successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid category data"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Category not found"
        )
    })
    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryResponse> updateCategory(

        @Parameter(
            description = "Unique category ID",
            example = "1",
            required = true
        )
        @PathVariable Long categoryId,

        @Valid @RequestBody UpdateCategoryRequest request,
        @AuthenticationPrincipal UserAccount currentUser
    ) {

        return ResponseEntity.ok(
            categoryService.updateCategory(
                categoryId,
                request
            )
        );
    }

    @Operation(
        summary = "Delete a category",
        description = "Deletes a category using its unique ID"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Category deleted successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Category not found"
        )
    })
    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(

        @Parameter(
            description = "Unique category ID",
            example = "1",
            required = true
        )
        @PathVariable Long categoryId,
        @AuthenticationPrincipal UserAccount currentUser
    ) {

        categoryService.deleteCategory(categoryId);

        return ResponseEntity.noContent().build();
    }
}