package com.ecommerce.shopee.engagement.review.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.shopee.engagement.review.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProduct_Id(Long productId, Pageable pageable);

    Page<Review> findByUser_Id(Long userId, Pageable pageable);

}
