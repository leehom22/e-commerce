package com.ecommerce.shopee.sales.payment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.shopee.sales.payment.dto.PaymentRequest;
import com.ecommerce.shopee.sales.payment.dto.PaymentResponse;
import com.ecommerce.shopee.sales.payment.dto.PaymentStatusRequest;
import com.ecommerce.shopee.sales.payment.service.PaymentService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Payment management APIs")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create payment")
    public ResponseEntity<PaymentResponse> create(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public PaymentResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public List<PaymentResponse> getByOrder(@PathVariable Long orderId) { return service.getByOrder(orderId); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public PaymentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PaymentStatusRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return service.updateStatus(id, request);
    }
}
