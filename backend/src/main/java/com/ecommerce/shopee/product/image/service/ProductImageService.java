package com.ecommerce.shopee.product.image.service;

import java.util.List;

import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.dto.CreateProductImageRequest;
import com.ecommerce.shopee.product.image.dto.ProductImageResponse;
import com.ecommerce.shopee.product.image.dto.UpdateProductImageRequest;

public interface ProductImageService {
    
    ProductImageResponse createImage(CreateProductImageRequest image);

    List<ProductImageResponse> getAllImages();

    ProductImageResponse getImageById(Long id);

    ProductImageResponse updateImage(Long id, UpdateProductImageRequest image);

    void deleteImage(Long id);

    List<ProductImageResponse> getImagesByProduct(Long productId);
}
