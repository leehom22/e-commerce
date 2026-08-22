package com.ecommerce.shopee.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.category.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long>{
    
}
