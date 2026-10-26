package com.ecommerce.shopee.product.image;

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

import com.ecommerce.shopee.product.image.dto.CreateProductImageRequest;
import com.ecommerce.shopee.product.image.dto.ProductImageResponse;
import com.ecommerce.shopee.product.image.dto.UpdateProductImageRequest;
import com.ecommerce.shopee.product.image.service.ProductImageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product-images")
@Tag(
        name = "Product Images",
        description = "Product image management APIs"
)
public class ProductImageController {

    private final ProductImageService imageService;

    public ProductImageController(ProductImageService imageService) {
        this.imageService = imageService;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @PostMapping
    @Operation(
            summary = "Create a product image",
            description = "Creates a new image for a product."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Product image created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid image data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    public ResponseEntity<ProductImageResponse> createImage(

            @Valid
            @RequestBody
            CreateProductImageRequest request,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        imageService.createImage(request)
                );
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @GetMapping
    @Operation(
            summary = "Get all product images",
            description = "Returns all product images."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Product images retrieved successfully"
    )
    public ResponseEntity<List<ProductImageResponse>> getAllImages() {

        return ResponseEntity.ok(
                imageService.getAllImages()
        );
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    @GetMapping("/{id}")
    @Operation(
            summary = "Get product image by ID",
            description = "Returns a product image using its ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product image found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product image not found"
            )
    })
    public ResponseEntity<ProductImageResponse> getImageById(

            @Parameter(
                    description = "Unique product image ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id

    ) {

        return ResponseEntity.ok(
                imageService.getImageById(id)
        );
    }


    // =========================================================
    // UPDATE
    // =========================================================

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a product image",
            description = "Updates an existing product image."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product image updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid image data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product image or product not found"
            )
    })
    public ResponseEntity<ProductImageResponse> updateImage(

            @Parameter(
                    description = "Unique product image ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @Valid
            @RequestBody
            UpdateProductImageRequest request,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        return ResponseEntity.ok(
                imageService.updateImage(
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
            summary = "Delete a product image",
            description = "Deletes an existing product image."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Product image deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Product image not found"
            )
    })
    public ResponseEntity<Void> deleteImage(

            @Parameter(
                    description = "Unique product image ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long id,

            @AuthenticationPrincipal
            UserAccount currentUser

    ) {

        imageService.deleteImage(id);

        return ResponseEntity.noContent().build();
    }


    // =========================================================
    // GET BY PRODUCT
    // =========================================================

    @GetMapping("/product/{productId}")
    @Operation(
            summary = "Get images by product",
            description = "Returns all images belonging to a product, ordered by display order."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product images retrieved successfully"
            )
    })
    public ResponseEntity<List<ProductImageResponse>> getImagesByProduct(

            @Parameter(
                    description = "Product ID",
                    example = "1",
                    required = true
            )
            @PathVariable Long productId

    ) {

        return ResponseEntity.ok(
                imageService.getImagesByProduct(productId)
        );
    }
}