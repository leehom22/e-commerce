package com.ecommerce.shopee.product.category.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.product.category.dto.CategoryResponse;
import com.ecommerce.shopee.product.category.dto.CreateCategoryRequest;
import com.ecommerce.shopee.product.category.dto.UpdateCategoryRequest;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "categoryId", ignore = true)
    @Mapping(target = "parent", ignore = true)
    Category toEntity(CreateCategoryRequest request);

    @Mapping(target = "categoryId", ignore = true)
    @Mapping(target = "parent", ignore = true)
    void updateEntity(
        UpdateCategoryRequest request,
        @MappingTarget Category category
    );

    @Mapping(target = "parentId", source = "parent.categoryId")
    CategoryResponse toResponse(Category category);
}
