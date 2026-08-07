package com.ecommerce.shopee.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long>{
    
}
