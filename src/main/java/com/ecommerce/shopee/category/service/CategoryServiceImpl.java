package com.ecommerce.shopee.category.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.shopee.category.Category;
import com.ecommerce.shopee.category.CategoryRepository;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;

@Service
public class CategoryServiceImpl implements CategoryService{
    
    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public void createCategory(Category category) {
        categoryRepository.save(category);
    }

    @Override
    public String deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        categoryRepository.delete(category);
        return "Category with ID " + categoryId + " deleted successfully";
        
    }

    @Override
    public Category updateCategory(Category category, Long categoryId){
        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        savedCategory.setCategoryName(category.getCategoryName());
        return categoryRepository.save(savedCategory);
    }
}
