package com.ecommerce.shopee.sales.shipment.controller;

import com.ecommerce.shopee.sales.shipment.dto.ShipmentRequest;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentResponse;
import com.ecommerce.shopee.sales.shipment.dto.ShipmentStatusRequest;
import com.ecommerce.shopee.sales.shipment.service.ShipmentService;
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
@RequestMapping("/api/shipments")
@Tag(name = "Shipments", description = "Shipment management APIs")
public class ShipmentController {
    private final ShipmentService service;

    public ShipmentController(ShipmentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create shipment")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ResponseEntity<ShipmentResponse> create(
            @Valid @RequestBody ShipmentRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    public ShipmentResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/order/{orderId}")
    public List<ShipmentResponse> getByOrder(@PathVariable Long orderId) { return service.getByOrder(orderId); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    public ShipmentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ShipmentStatusRequest request,
            @AuthenticationPrincipal UserAccount currentUser) {
        return service.updateStatus(id, request);
    }
}
