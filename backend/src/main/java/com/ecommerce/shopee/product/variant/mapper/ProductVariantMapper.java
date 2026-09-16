package com.ecommerce.shopee.product.variant.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.product.variant.ProductVariant;
import com.ecommerce.shopee.product.variant.dto.CreateProductVariantRequest;
import com.ecommerce.shopee.product.variant.dto.ProductVariantResponse;
import com.ecommerce.shopee.product.variant.dto.UpdateProductVariantRequest;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductVariant toEntity(CreateProductVariantRequest request);

    @Mapping(target = "id",ignore = true) 
    @Mapping(target = "product", ignore = true)
    void updateEntity(
        UpdateProductVariantRequest request,
        @MappingTarget ProductVariant variant
    );

    @Mapping(
        target = "productId",
        source = "product.id"
    )
    ProductVariantResponse toResponse(ProductVariant variant);
}
