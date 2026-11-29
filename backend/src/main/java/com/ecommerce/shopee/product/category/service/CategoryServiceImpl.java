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

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Parent category not found with id: " + request.getParentId()
                    ));
            category.setParent(parent);
        }

        String slug = (request.getSlug() != null && !request.getSlug().isBlank())
                ? toSlug(request.getSlug())
                : toSlug(request.getCategoryName());

        if (categoryRepository.existsBySlug(slug)) {
            throw new ResourceConflictException("Category slug already exists: " + slug);
        }
        category.setSlug(slug);

        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + categoryId
                ));
        return categoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request) {
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + categoryId
                ));

        categoryMapper.updateEntity(request, existingCategory);

        if (request.getParentId() != null) {
            if (request.getParentId().equals(categoryId)) {
                throw new ResourceConflictException("Category cannot be its own parent");
            }
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Parent category not found with id: " + request.getParentId()
                    ));
            existingCategory.setParent(parent);
        } else {
            existingCategory.setParent(null);
        }

        if (request.getSlug() != null && !request.getSlug().isBlank()) {
            String slug = toSlug(request.getSlug());
            categoryRepository.findBySlug(slug).ifPresent(other -> {
                if (!other.getCategoryId().equals(categoryId)) {
                    throw new ResourceConflictException("Category slug already exists: " + slug);
                }
            });
            existingCategory.setSlug(slug);
        }

        Category updatedCategory = categoryRepository.save(existingCategory);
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

        boolean hasChildren = !categoryRepository.findByParent_CategoryId(categoryId).isEmpty();
        if (hasChildren) {
            throw new ResourceConflictException(
                    "Cannot delete category because child categories are associated with it");
        }

        categoryRepository.delete(category);
    }

    private String toSlug(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
