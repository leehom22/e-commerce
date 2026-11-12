package com.ecommerce.shopee.seller.application.dto;

import java.time.LocalDateTime;

import com.ecommerce.shopee.seller.application.SellerApplication;
import com.ecommerce.shopee.seller.application.SellerApplicationStatus;

public record SellerApplicationResponse(
        Long id,
        Long applicantUserId,
        String applicantEmail,
        String shopName,
        String businessContact,
        String description,
        SellerApplicationStatus status,
        LocalDateTime submittedAt,
        Long reviewedByUserId,
        LocalDateTime reviewedAt,
        String rejectionReason) {

    public static SellerApplicationResponse from(SellerApplication application) {
        return new SellerApplicationResponse(
                application.getId(),
                application.getApplicant().getId(),
                application.getApplicant().getEmail(),
                application.getShopName(),
                application.getBusinessContact(),
                application.getDescription(),
                application.getStatus(),
                application.getSubmittedAt(),
                application.getReviewedBy() == null ? null : application.getReviewedBy().getId(),
                application.getReviewedAt(),
                application.getRejectionReason());
    }
}
