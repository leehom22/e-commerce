package com.ecommerce.shopee.product.variant.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.ProductVariantRepository;
import com.ecommerce.shopee.product.variant.dto.CreateProductVariantRequest;
import com.ecommerce.shopee.product.variant.dto.ProductVariantResponse;
import com.ecommerce.shopee.product.variant.dto.UpdateProductVariantRequest;
import com.ecommerce.shopee.product.variant.mapper.ProductVariantMapper;

@Service
@Transactional
public class ProductVariantServiceImpl implements ProductVariantService {

    private final ProductVariantRepository variantRepository;

    private final ProductRepository productRepository;

    private final ProductVariantMapper variantMapper;

    public ProductVariantServiceImpl(
            ProductVariantRepository variantRepository,
            ProductRepository productRepository,
            ProductVariantMapper variantMapper) {
        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
        this.variantMapper = variantMapper;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @Override
    public ProductVariantResponse createVariant(
            CreateProductVariantRequest request
    ) {
        if (variantRepository.existsBySku(request.getSku())) {
            throw new ResourceConflictException(
                    "Product variant SKU already exists: " + request.getSku()
            );
        }

        // Find the product
        Product product = productRepository.findById(
                request.getProductId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Product not found with id: "
                                + request.getProductId()
                )
        );

        // Convert DTO -> Entity
        ProductVariant variant =
                variantMapper.toEntity(request);

        // Set Product relationship
        variant.setProduct(product);

        // Save entity
        ProductVariant savedVariant =
                variantRepository.save(variant);

        // Convert Entity -> Response DTO
        return variantMapper.toResponse(savedVariant);
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getAllVariants() {

        return variantRepository.findAll()
                .stream()
                .map(variantMapper::toResponse)
                .toList();
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public ProductVariantResponse getVariantById(
            Long id
    ) {

        ProductVariant variant =
                variantRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Product variant not found with id: "
                                                + id
                                )
                        );

        return variantMapper.toResponse(variant);
    }


    // =========================================================
    // UPDATE
    // =========================================================

    @Override
    public ProductVariantResponse updateVariant(
            Long id,
            UpdateProductVariantRequest request
    ) {

        // Find existing variant
        ProductVariant existingVariant =
                variantRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Product variant not found with id: "
                                                + id
                                )
                        );

        if (variantRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new ResourceConflictException(
                    "Product variant SKU already exists: " + request.getSku()
            );
        }

        // Find product
        Product product =
                productRepository.findById(
                        request.getProductId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: "
                                        + request.getProductId()
                        )
                );

        // Update normal fields using MapStruct
        variantMapper.updateEntity(
                request,
                existingVariant
        );

        // Update Product relationship
        existingVariant.setProduct(product);

        // Save
        ProductVariant updatedVariant =
                variantRepository.save(existingVariant);

        // Convert Entity -> Response DTO
        return variantMapper.toResponse(updatedVariant);
    }


    // =========================================================
    // DELETE
    // =========================================================

    @Override
    public void deleteVariant(
            Long id
    ) {

        ProductVariant existingVariant =
                variantRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Product variant not found with id: "
                                                + id
                                )
                        );

        variantRepository.delete(existingVariant);
    }


    // =========================================================
    // GET BY PRODUCT
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getVariantsByProductId(
            Long productId
    ) {

        return variantRepository
                .findByProduct_Id(productId)
                .stream()
                .map(variantMapper::toResponse)
                .toList();
    }
}