package com.ecommerce.shopee.seller.application;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.seller.application.dto.RejectSellerApplicationRequest;
import com.ecommerce.shopee.seller.application.dto.SellerApplicationResponse;
import com.ecommerce.shopee.seller.application.dto.SubmitSellerApplicationRequest;
import com.ecommerce.shopee.user.userAccount.UserAccount;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/seller-applications")
@RequiredArgsConstructor
public class SellerApplicationController {
    private final SellerApplicationService applicationService;

    @PostMapping
    public ResponseEntity<SellerApplicationResponse> submit(
            @AuthenticationPrincipal UserAccount currentUser,
            @Valid @RequestBody SubmitSellerApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.submit(currentUser, request));
    }

    @GetMapping("/mine")
    public ResponseEntity<SellerApplicationResponse> getMine(@AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.ok(applicationService.getLatestForApplicant(currentUser.getId()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SellerApplicationResponse>> getPending() {
        return ResponseEntity.ok(applicationService.getPendingApplications());
    }

    @PostMapping("/{applicationId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SellerApplicationResponse> approve(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserAccount reviewer) {
        return ResponseEntity.ok(applicationService.approve(applicationId, reviewer));
    }

    @PostMapping("/{applicationId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SellerApplicationResponse> reject(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserAccount reviewer,
            @Valid @RequestBody RejectSellerApplicationRequest request) {
        return ResponseEntity.ok(applicationService.reject(applicationId, reviewer, request));
    }
}
