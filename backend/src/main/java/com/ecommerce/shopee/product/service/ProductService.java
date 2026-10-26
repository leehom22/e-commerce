package com.ecommerce.shopee.product.service;

import java.util.List;

import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.dto.CreateProductRequest;
import com.ecommerce.shopee.product.dto.ProductResponse;
import com.ecommerce.shopee.product.dto.UpdateProductRequest;

public interface ProductService {

    ProductResponse createProduct(CreateProductRequest product, Long sellerId);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    List<ProductResponse> getProductsBySeller(Long sellerId);

    List<ProductResponse> getProductsByStatus(String status);
    
    ProductResponse updateProduct(Long id, UpdateProductRequest product, Long currentUserId);

    void deleteProduct(Long id, Long currentUserId);

}
