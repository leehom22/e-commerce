package com.ecommerce.shopee.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.product.dto.CreateProductRequest;
import com.ecommerce.shopee.product.dto.ProductResponse;
import com.ecommerce.shopee.product.dto.UpdateProductRequest;
import com.ecommerce.shopee.product.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/products")
@RequiredArgsConstructor 
@Tag (name = "Product Controller", description = "Handles product-related operations")
public class ProductController {
    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<ProductResponse> createProduct(@RequestBody CreateProductRequest product) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(product));
    }
    
    @GetMapping
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestBody UpdateProductRequest product
    ) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(
            @PathVariable Long categoryId
    ) {
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
    }

    @GetMapping("/seller/{sellerId}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<List<ProductResponse>> getProductsBySeller(
            @PathVariable Long sellerId
    ) {
        return ResponseEntity.ok(productService.getProductsBySeller(sellerId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Product catalog endpoint")
    public ResponseEntity<List<ProductResponse>> getProductsByStatus(
            @PathVariable String status
    ) {
        return ResponseEntity.ok(productService.getProductsByStatus(status));
    }
}
