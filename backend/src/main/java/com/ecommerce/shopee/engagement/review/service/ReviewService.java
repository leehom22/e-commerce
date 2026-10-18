package com.ecommerce.shopee.engagement.review.service;

import java.util.List;

import com.ecommerce.shopee.engagement.review.dto.CreateReviewRequest;
import com.ecommerce.shopee.engagement.review.dto.ReviewResponse;
import com.ecommerce.shopee.engagement.review.dto.UpdateReviewRequest;

public interface ReviewService {

    ReviewResponse create(CreateReviewRequest request);

    List<ReviewResponse> getAll();

    ReviewResponse getById(Long id);

    List<ReviewResponse> getByProduct(Long productId);

    List<ReviewResponse> getByUser(Long userId);

    ReviewResponse update(Long id, UpdateReviewRequest request);

    void delete(Long id);
}
