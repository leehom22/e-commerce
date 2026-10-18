package com.ecommerce.shopee.product.image.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.ProductImageRepository;
import com.ecommerce.shopee.product.image.dto.CreateProductImageRequest;
import com.ecommerce.shopee.product.image.dto.ProductImageResponse;
import com.ecommerce.shopee.product.image.dto.UpdateProductImageRequest;
import com.ecommerce.shopee.product.image.mapper.ProductImageMapper;

@Service
@Transactional
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageRepository imageRepository;

    private final ProductRepository productRepository;

    private final ProductImageMapper imageMapper;

    public ProductImageServiceImpl(
            ProductImageRepository imageRepository,
            ProductRepository productRepository,
            ProductImageMapper imageMapper) {
        this.imageRepository = imageRepository;
        this.productRepository = productRepository;
        this.imageMapper = imageMapper;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @Override
    public ProductImageResponse createImage(
            CreateProductImageRequest request
    ) {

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
        ProductImage image = imageMapper.toEntity(request);

        // Set Product relationship
        image.setProduct(product);

        // Save image
        ProductImage savedImage = imageRepository.save(image);

        // Convert Entity -> Response DTO
        return imageMapper.toResponse(savedImage);
    }


    // =========================================================
    // GET ALL
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getAllImages() {

        return imageRepository.findAll()
                .stream()
                .map(imageMapper::toResponse)
                .toList();
    }


    // =========================================================
    // GET BY ID
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public ProductImageResponse getImageById(
            Long id
    ) {

        ProductImage image = imageRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Image not found with id: " + id
                        )
                );

        return imageMapper.toResponse(image);
    }


    // =========================================================
    // UPDATE
    // =========================================================

    @Override
    public ProductImageResponse updateImage(
            Long id,
            UpdateProductImageRequest request
    ) {

        // Find existing image
        ProductImage existingImage =
                imageRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Image not found with id: " + id
                                )
                        );

        // Find product
        Product product = productRepository.findById(
                request.getProductId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Product not found with id: "
                                + request.getProductId()
                )
        );

        // Update fields using MapStruct
        imageMapper.updateEntity(
                request,
                existingImage
        );

        // Update Product relationship
        existingImage.setProduct(product);

        // Save updated image
        ProductImage updatedImage =
                imageRepository.save(existingImage);

        // Convert Entity -> Response DTO
        return imageMapper.toResponse(updatedImage);
    }


    // =========================================================
    // DELETE
    // =========================================================

    @Override
    public void deleteImage(
            Long id
    ) {

        ProductImage existingImage =
                imageRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Image not found with id: " + id
                                )
                        );

        imageRepository.delete(existingImage);
    }


    // =========================================================
    // GET BY PRODUCT
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getImagesByProduct(
            Long productId
    ) {

        return imageRepository
                .findByProduct_IdOrderByDisplayOrderAsc(productId)
                .stream()
                .map(imageMapper::toResponse)
                .toList();
    }
}