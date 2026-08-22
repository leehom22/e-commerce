package com.ecommerce.shopee.category.service;

import java.util.List;

import com.ecommerce.shopee.category.model.Category;

public interface CategoryService {
    List<Category> getAllCategories();
    void createCategory(Category category);
    String deleteCategory(Long categoryId);
    Category updateCategory(Category category, Long categoryId);
}
