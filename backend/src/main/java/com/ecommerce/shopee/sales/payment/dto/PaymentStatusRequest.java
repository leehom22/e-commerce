package com.ecommerce.shopee.sales.payment.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentStatusRequest(
    @NotNull PaymentStatus status
) {}
