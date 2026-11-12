package com.ecommerce.shopee.seller.application;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopee.auth.role.Role;
import com.ecommerce.shopee.auth.role.RoleRepository;
import com.ecommerce.shopee.auth.role.type.RoleType;
import com.ecommerce.shopee.auth.role.userRole.UserRole;
import com.ecommerce.shopee.auth.role.userRole.UserRoleRepository;
import com.ecommerce.shopee.common.exception.ResourceConflictException;
import com.ecommerce.shopee.common.exception.ResourceNotFoundException;
import com.ecommerce.shopee.seller.application.dto.RejectSellerApplicationRequest;
import com.ecommerce.shopee.seller.application.dto.SellerApplicationResponse;
import com.ecommerce.shopee.seller.application.dto.SubmitSellerApplicationRequest;
import com.ecommerce.shopee.user.userAccount.UserAccount;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class SellerApplicationService {
    private final SellerApplicationRepository applicationRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public SellerApplicationResponse submit(UserAccount applicant, SubmitSellerApplicationRequest request) {
        if (userRoleRepository.existsByUserAccountIdAndRoleName(applicant.getId(), RoleType.SELLER)) {
            throw new ResourceConflictException("Account already has the SELLER role");
        }
        if (applicationRepository.existsByApplicantIdAndStatus(applicant.getId(), SellerApplicationStatus.PENDING)) {
            throw new ResourceConflictException("A seller application is already pending");
        }

        SellerApplication application = new SellerApplication();
        application.setApplicant(applicant);
        application.setShopName(request.getShopName().trim());
        application.setBusinessContact(request.getBusinessContact().trim());
        application.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        return SellerApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public SellerApplicationResponse getLatestForApplicant(Long applicantId) {
        SellerApplication application = applicationRepository
                .findFirstByApplicantIdOrderBySubmittedAtDesc(applicantId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller application not found"));
        return SellerApplicationResponse.from(application);
    }

    @Transactional(readOnly = true)
    public List<SellerApplicationResponse> getPendingApplications() {
        return applicationRepository.findAllByStatusOrderBySubmittedAtAsc(SellerApplicationStatus.PENDING)
                .stream().map(SellerApplicationResponse::from).toList();
    }

    public SellerApplicationResponse approve(Long applicationId, UserAccount reviewer) {
        SellerApplication application = findPending(applicationId);

        Role sellerRole = roleRepository.findByName(RoleType.SELLER)
                .orElseThrow(() -> new IllegalStateException("SELLER role is not initialized"));

        if (!userRoleRepository.existsByUserAccountIdAndRoleName(application.getApplicant().getId(), RoleType.SELLER)) {
            UserRole userRole = new UserRole();
            userRole.setUserAccount(application.getApplicant());
            userRole.setRole(sellerRole);
            userRoleRepository.save(userRole);
        }

        application.setStatus(SellerApplicationStatus.APPROVED);
        application.setReviewedBy(reviewer);
        application.setReviewedAt(LocalDateTime.now());
        application.setRejectionReason(null);
        return SellerApplicationResponse.from(application);
    }

    public SellerApplicationResponse reject(Long applicationId, UserAccount reviewer,
            RejectSellerApplicationRequest request) {
        SellerApplication application = findPending(applicationId);
        application.setStatus(SellerApplicationStatus.REJECTED);
        application.setReviewedBy(reviewer);
        application.setReviewedAt(LocalDateTime.now());
        application.setRejectionReason(request.getReason().trim());
        return SellerApplicationResponse.from(application);
    }

    private SellerApplication findPending(Long applicationId) {
        SellerApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller application not found"));
        if (application.getStatus() != SellerApplicationStatus.PENDING) {
            throw new ResourceConflictException("Only pending applications can be reviewed");
        }
        return application;
    }
}
