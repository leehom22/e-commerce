package com.ecommerce.shopee.seller.application;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerApplicationRepository extends JpaRepository<SellerApplication, Long> {
    boolean existsByApplicantIdAndStatus(Long applicantId, SellerApplicationStatus status);

    Optional<SellerApplication> findFirstByApplicantIdOrderBySubmittedAtDesc(Long applicantId);

    List<SellerApplication> findAllByStatusOrderBySubmittedAtAsc(SellerApplicationStatus status);
}
