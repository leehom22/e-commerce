package com.ecommerce.shopee.product.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecommerce.shopee.product.dto.CreateProductRequest;
import com.ecommerce.shopee.product.dto.ProductResponse;
import com.ecommerce.shopee.product.dto.UpdateProductRequest;

public interface ProductService {

    ProductResponse createProduct(CreateProductRequest product, Long sellerId);

    Page<ProductResponse> getAllProducts(Pageable pageable);

    ProductResponse getProductById(Long id);

    Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable);

    Page<ProductResponse> getProductsBySeller(Long sellerId, Pageable pageable);

    Page<ProductResponse> getProductsByStatus(String status, Pageable pageable);
    
    ProductResponse updateProduct(Long id, UpdateProductRequest product, Long currentUserId);

    void deleteProduct(Long id, Long currentUserId);

}
