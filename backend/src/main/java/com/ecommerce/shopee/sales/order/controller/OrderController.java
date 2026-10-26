package com.ecommerce.shopee.sales.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.shopee.sales.order.dto.CreateOrderRequest;
import com.ecommerce.shopee.sales.order.dto.OrderResponse;
import com.ecommerce.shopee.sales.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.shopee.sales.order.entity.OrderStatus;
import com.ecommerce.shopee.sales.order.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ecommerce.shopee.user.userAccount.UserAccount;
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
        CreateOrderRequest orderRequest = request.userId() == null || !request.userId().equals(currentUser.getId())
                ? new CreateOrderRequest(currentUser.getId(), request.addressId(), request.couponId(), request.shippingFee(), request.tax(), request.items())
                : request;
        return ResponseEntity.
            status(HttpStatus.CREATED).
            body(service.create(orderRequest));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user's orders")
    public List<OrderResponse> getMyOrders(
            @AuthenticationPrincipal UserAccount currentUser) {
        return service.getByUser(currentUser.getId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public OrderResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping ("/user/{userId}")
    @Operation (summary = "Get order by user ID")
    public List<OrderResponse> getByUser(@PathVariable Long userId){
        return service.getByUser(userId);
    }

    @GetMapping 
    @Operation (summary = "Get orders by status")
    public List<OrderResponse> getByStatus(
        @RequestParam(required = false) OrderStatus status
    ) {
        return status == null ? service.getAll() : service.getByStatus(status);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status")
    public OrderResponse updateStatus(
        @PathVariable Long id,
        @RequestParam OrderStatus status,
        @AuthenticationPrincipal UserAccount currentUser
    ) {
        return service.updateStatus(id, new UpdateOrderStatusRequest(status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable Long id,
        @AuthenticationPrincipal UserAccount currentUser
    ) {
        service.delete(id);
    }
}
