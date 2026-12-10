package com.ecommerce.shopee.engagement.review.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ecommerce.shopee.engagement.review.dto.CreateReviewRequest;
import com.ecommerce.shopee.engagement.review.dto.ReviewResponse;
import com.ecommerce.shopee.engagement.review.dto.UpdateReviewRequest;

public interface ReviewService {

    ReviewResponse create(CreateReviewRequest request);

    Page<ReviewResponse> getAll(Pageable pageable);

    ReviewResponse getById(Long id);

    Page<ReviewResponse> getByProduct(Long productId, Pageable pageable);

    Page<ReviewResponse> getByUser(Long userId, Pageable pageable);

    ReviewResponse update(Long id, UpdateReviewRequest request);

    void delete(Long id);
}
