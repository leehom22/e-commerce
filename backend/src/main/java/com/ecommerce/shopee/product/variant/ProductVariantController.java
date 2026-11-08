package com.ecommerce.shopee.product.variant;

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

import com.ecommerce.shopee.product.variant.dto.CreateProductVariantRequest;
import com.ecommerce.shopee.product.variant.dto.ProductVariantResponse;
import com.ecommerce.shopee.product.variant.dto.UpdateProductVariantRequest;
import com.ecommerce.shopee.product.variant.service.ProductVariantService;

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
@RequestMapping("/api/product-variants")
@Tag(
        name = "Product Variants",
        description = "Product variant management APIs"
)
public class ProductVariantController {

    private final ProductVariantService variantService;

    public ProductVariantController(ProductVariantService variantService) {
        this.variantService = variantService;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @PostMapping
    @Operation(
            summary = "Create a new product variant",
            description = "Creates a new variant for an existing product."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Product variant created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid variant data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductVariantResponse> createVariant(

            @Valid
            @RequestBody
            CreateProductVariantRequest request,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        variantService.createVariant(request)
                );
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @GetMapping
    @Operation(
            summary = "Get all product variants",
            description = "Returns all product variants."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Product variants retrieved successfully"
    )
    public ResponseEntity<List<ProductVariantResponse>> getAllVariants() {

        return ResponseEntity.ok(
                variantService.getAllVariants()
        );
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    @GetMapping("/{id}")
    @Operation(
            summary = "Get a product variant by ID",
            description = "Returns a product variant using its unique ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product variant found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product variant not found"
            )
    })
    public ResponseEntity<ProductVariantResponse> getVariantById(

            @Parameter(
                    description = "Unique product variant ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id

    ) {

        return ResponseEntity.ok(
                variantService.getVariantById(id)
        );
    }


    // =========================================================
    // UPDATE
    // =========================================================

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a product variant",
            description = "Updates an existing product variant."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product variant updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid variant data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product variant or product not found"
            )
    })
    public ResponseEntity<ProductVariantResponse> updateVariant(

            @Parameter(
                    description = "Unique product variant ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @Valid
            @RequestBody
            UpdateProductVariantRequest request,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        return ResponseEntity.ok(
                variantService.updateVariant(
                        id,
                        request
                )
        );
    }


    // =========================================================
    // DELETE
    // =========================================================

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a product variant",
            description = "Deletes an existing product variant."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Product variant deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product variant not found"
            )
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVariant(

            @Parameter(
                    description = "Unique product variant ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        variantService.deleteVariant(id);

        return ResponseEntity.noContent().build();
    }


    // =========================================================
    // GET BY PRODUCT
    // =========================================================

    @GetMapping("/product/{productId}")
    @Operation(
            summary = "Get all variants for a product",
            description = "Returns all variants belonging to a specific product."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Product variants retrieved successfully"
    )
    public ResponseEntity<List<ProductVariantResponse>> getVariantsByProductId(

            @Parameter(
                    description = "Product ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long productId

    ) {

        return ResponseEntity.ok(
                variantService.getVariantsByProductId(productId)
        );
    }
}