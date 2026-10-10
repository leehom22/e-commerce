package com.ecommerce.shopee.sales.shipment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ShipmentRequest(
        @NotNull Long orderId,
        @NotBlank String carrier,
        @NotBlank String trackingNumber
) {}
