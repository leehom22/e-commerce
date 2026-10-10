package com.ecommerce.shopee.sales.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id, 
        Long orderId, 
        PaymentMethod method, 
        PaymentStatus status,
        String transactionId, 
        LocalDateTime paidAt,
        BigDecimal amount
) {}

