package com.ecommerce.shopee.engagement.review.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.engagement.review.Review;
import com.ecommerce.shopee.engagement.review.dto.CreateReviewRequest;
import com.ecommerce.shopee.engagement.review.dto.ReviewResponse;
import com.ecommerce.shopee.engagement.review.dto.UpdateReviewRequest;
import com.ecommerce.shopee.engagement.review.mapper.ReviewMapper;
import com.ecommerce.shopee.engagement.review.repository.ReviewRepository;
import com.ecommerce.shopee.product.Product;
import com.ecommerce.shopee.product.ProductRepository;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import com.ecommerce.shopee.user.userAccount.UserAccountRepository;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserAccountRepository userAccountRepository;
    private final ProductRepository productRepository;
    private final ReviewMapper reviewMapper;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            UserAccountRepository userAccountRepository,
            ProductRepository productRepository,
            ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.userAccountRepository = userAccountRepository;
        this.productRepository = productRepository;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public ReviewResponse create(CreateReviewRequest request) {
        UserAccount user = userAccountRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.productId()));

        Review review = reviewMapper.toEntity(request);
        review.setUser(user);
        review.setProduct(product);
        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getAll(Pageable pageable) {
        return reviewRepository.findAll(pageable)
                .map(reviewMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getById(Long id) {
        return reviewMapper.toResponse(findReview(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getByProduct(Long productId, Pageable pageable) {
        return reviewRepository.findByProduct_Id(productId, pageable)
                .map(reviewMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getByUser(Long userId, Pageable pageable) {
        return reviewRepository.findByUser_Id(userId, pageable)
                .map(reviewMapper::toResponse);
    }

    @Override
    public ReviewResponse update(Long id, UpdateReviewRequest request) {
        Review review = findReview(id);
        reviewMapper.updateEntity(request, review);
        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    public void delete(Long id) {
        Review review = findReview(id);
        reviewRepository.delete(review);
    }

    private Review findReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + id));
    }
}
