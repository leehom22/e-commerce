package com.ecommerce.shopee.sales.order.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.service.OrderService;
import com.ecommerce.shopee.user.userAccount.UserAccount;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "APIs for managing orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping 
    @Operation(summary = "Create an order")
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.
            status(HttpStatus.CREATED).
            body(service.create(request, currentUser.getId()));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user's orders")
    public Page<OrderResponse> getMyOrders(
            @AuthenticationPrincipal UserAccount currentUser,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getByUser(currentUser.getId(), pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public OrderResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get order by user ID")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public Page<OrderResponse> getByUser(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.getByUser(userId, pageable);
    }

    @GetMapping 
    @Operation(summary = "Get orders by status")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public Page<OrderResponse> getByStatus(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return status == null ? service.getAll(pageable) : service.getByStatus(status, pageable);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public OrderResponse updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            @AuthenticationPrincipal UserAccount currentUser) {
        return service.updateStatus(id, new UpdateOrderStatusRequest(status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserAccount currentUser) {
        service.delete(id);
    }
}
