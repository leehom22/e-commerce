package com.ecommerce.shopee.product.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.dto.CreateProductRequest;
import com.ecommerce.shopee.product.dto.ProductResponse;
import com.ecommerce.shopee.product.dto.UpdateProductRequest;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "seller", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "seller", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
        UpdateProductRequest request,
        @MappingTarget Product product
    );

    @Mapping(
        target = "categoryId",
        source = "category.categoryId"
    )
    @Mapping(target = "sellerId", source = "seller.id")
    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(List<Product> products);
}
