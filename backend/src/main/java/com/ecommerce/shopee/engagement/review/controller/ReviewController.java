package com.ecommerce.shopee.engagement.review.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.engagement.review.dto.CreateReviewRequest;
import com.ecommerce.shopee.engagement.review.dto.ReviewResponse;
import com.ecommerce.shopee.engagement.review.dto.UpdateReviewRequest;
import com.ecommerce.shopee.engagement.review.service.ReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Product review APIs")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @Operation(summary = "Create a review")
    public ResponseEntity<ReviewResponse> create(
            @Valid @RequestBody CreateReviewRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        CreateReviewRequest reviewRequest = request.userId() == null || !request.userId().equals(currentUser.getId())
                ? new CreateReviewRequest(currentUser.getId(), request.productId(), request.rating(), request.comment())
                : request;
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(reviewRequest));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user's reviews")
    public Page<ReviewResponse> getMyReviews(
            @AuthenticationPrincipal UserAccount currentUser,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.getByUser(currentUser.getId(), pageable);
    }

    @GetMapping
    @Operation(summary = "Get all reviews")
    public Page<ReviewResponse> getAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a review by ID")
    public ReviewResponse getById(@PathVariable Long id) {
        return reviewService.getById(id);
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get reviews for a product")
    public Page<ReviewResponse> getByProduct(
            @PathVariable Long productId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.getByProduct(productId, pageable);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get reviews by a user")
    public Page<ReviewResponse> getByUser(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return reviewService.getByUser(userId, pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a review")
    public ReviewResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return reviewService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a review")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserAccount currentUser) {
        reviewService.delete(id);
    }
}
