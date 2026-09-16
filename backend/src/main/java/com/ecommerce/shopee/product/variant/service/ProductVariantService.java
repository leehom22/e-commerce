package com.ecommerce.shopee.product.variant.service;

import java.util.List;

import com.ecommerce.shopee.product.variant.dto.CreateProductVariantRequest;
import com.ecommerce.shopee.product.variant.dto.ProductVariantResponse;
import com.ecommerce.shopee.product.variant.dto.UpdateProductVariantRequest;

public interface ProductVariantService {

    ProductVariantResponse createVariant(
            CreateProductVariantRequest request
    );

    List<ProductVariantResponse> getAllVariants();

    ProductVariantResponse getVariantById(
            Long id
    );

    ProductVariantResponse updateVariant(
            Long id,
            UpdateProductVariantRequest request
    );

    void deleteVariant(
            Long id
    );

    List<ProductVariantResponse> getVariantsByProductId(
            Long productId
    );
}