package com.ecommerce.shopee.sales.shipment.dto;

import jakarta.validation.constraints.NotNull;

public record ShipmentStatusRequest(
    @NotNull ShipmentStatus status
) {}
