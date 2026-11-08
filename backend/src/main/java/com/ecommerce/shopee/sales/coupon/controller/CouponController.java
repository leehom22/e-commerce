package com.ecommerce.shopee.sales.coupon.controller;

import com.ecommerce.shopee.sales.coupon.dto.CouponRequest;
import com.ecommerce.shopee.sales.coupon.dto.CouponResponse;
import com.ecommerce.shopee.sales.coupon.service.CouponService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
import java.util.List;

@RestController 
@RequestMapping ("/api/coupons")
@Tag (name = "Coupons", description = "Coupon management APIs")
public class CouponController {
    private final CouponService service;

    public CouponController(CouponService service) {
        this.service = service;
    }

    @PostMapping 
    @Operation (summary = "Create coupon")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<CouponResponse> create(
            @Valid @RequestBody CouponRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<CouponResponse> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public CouponResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/code/{code}")
    public CouponResponse getByCode(@PathVariable String code) { return service.getByCode(code); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public CouponResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CouponRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return service.update(id, request);
    }

    @DeleteMapping ("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SELLER')")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserAccount currentUser) { service.delete(id); }
}
