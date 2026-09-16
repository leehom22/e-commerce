package com.ecommerce.shopee.product.category.service;

import java.util.List;

import com.ecommerce.shopee.product.category.dto.CategoryResponse;
import com.ecommerce.shopee.product.category.dto.CreateCategoryRequest;
import com.ecommerce.shopee.product.category.dto.UpdateCategoryRequest;

public interface CategoryService {

    List<CategoryResponse> getAllCategories();

    CategoryResponse createCategory(CreateCategoryRequest request);

    CategoryResponse getCategoryById(Long categoryId);

    CategoryResponse updateCategory(
        Long categoryId,
        UpdateCategoryRequest request
    );

    void deleteCategory(Long categoryId);
}