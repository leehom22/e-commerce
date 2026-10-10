package com.ecommerce.shopee.sales.payment.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotNull Long orderId,
        @NotNull PaymentMethod method,
        @NotBlank String transactionId,
        @NotNull @DecimalMin ("0.01") BigDecimal amount
) {}