package com.ecommerce.shopee.engagement.review.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.engagement.review.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProduct_IdOrderByCreatedAtDesc(Long productId);

    List<Review> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
