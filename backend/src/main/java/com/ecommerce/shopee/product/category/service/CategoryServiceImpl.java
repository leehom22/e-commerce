package com.ecommerce.shopee.product.category.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.product.category.Category;
import com.ecommerce.shopee.product.category.CategoryRepository;
import com.ecommerce.shopee.product.category.dto.CategoryResponse;
import com.ecommerce.shopee.product.category.dto.CreateCategoryRequest;
import com.ecommerce.shopee.product.category.dto.UpdateCategoryRequest;
import com.ecommerce.shopee.product.category.mapper.CategoryMapper;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        Category category = categoryMapper.toEntity(request);

        Category savedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Category not found with id: " + categoryId
                    )
                );

        return categoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse updateCategory(
            Long categoryId,
            UpdateCategoryRequest request) {

        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Category not found with id: " + categoryId
                    )
                );

        categoryMapper.updateEntity(request, existingCategory);

        Category updatedCategory =
                categoryRepository.save(existingCategory);

        return categoryMapper.toResponse(updatedCategory);
    }

    @Override
        public void deleteCategory(Long categoryId) {

                Category category = categoryRepository.findById(categoryId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Category not found with id: " + categoryId));

                boolean hasProducts = productRepository.existsByCategory_CategoryId(categoryId);

                if (hasProducts) {
                        throw new ResourceConflictException(
                                        "Cannot delete category because products are associated with it");
                }

                categoryRepository.delete(category);
        }
}