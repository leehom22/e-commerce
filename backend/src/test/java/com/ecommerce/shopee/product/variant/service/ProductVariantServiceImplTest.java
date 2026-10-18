package com.ecommerce.shopee.product.variant.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.product.variant.dto.CreateProductVariantRequest;
import com.ecommerce.shopee.product.variant.dto.UpdateProductVariantRequest;
import com.ecommerce.shopee.product.variant.mapper.ProductVariantMapper;

class ProductVariantServiceImplTest {

    private ProductVariantRepository variantRepository;
    private ProductRepository productRepository;
    private ProductVariantServiceImpl service;

    @BeforeEach
    void setUp() {
        variantRepository = mock(ProductVariantRepository.class);
        productRepository = mock(ProductRepository.class);
        service = new ProductVariantServiceImpl(
                variantRepository,
                productRepository,
                mock(ProductVariantMapper.class));
    }

    @Test
    void createVariantRejectsDuplicateSku() {
        CreateProductVariantRequest request = new CreateProductVariantRequest();
        request.setSku("KB-BLK-RGB-001");
        when(variantRepository.existsBySku(request.getSku())).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> service.createVariant(request));

        verify(productRepository, never()).findById(request.getProductId());
    }

    @Test
    void updateVariantRejectsSkuUsedByAnotherVariant() {
        Long variantId = 2L;
        UpdateProductVariantRequest request = new UpdateProductVariantRequest();
        request.setProductId(5L);
        request.setSku("KB-BLK-RGB-001");
        when(variantRepository.findById(variantId)).thenReturn(Optional.of(new ProductVariant()));
        when(variantRepository.existsBySkuAndIdNot(request.getSku(), variantId)).thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> service.updateVariant(variantId, request));

        verify(productRepository, never()).findById(request.getProductId());
    }
}
