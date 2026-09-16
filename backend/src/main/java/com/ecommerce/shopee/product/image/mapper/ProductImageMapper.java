package com.ecommerce.shopee.product.image.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.product.image.ProductImage;
import com.ecommerce.shopee.product.image.dto.CreateProductImageRequest;
import com.ecommerce.shopee.product.image.dto.ProductImageResponse;
import com.ecommerce.shopee.product.image.dto.UpdateProductImageRequest;

@Mapper(componentModel = "spring")
public interface ProductImageMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductImage toEntity(CreateProductImageRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    void updateEntity(
        UpdateProductImageRequest request,
        @MappingTarget ProductImage image 
    );

    @Mapping(
        target = "productId",
        source = "product.id"
    )
    ProductImageResponse toResponse(ProductImage image);
}
