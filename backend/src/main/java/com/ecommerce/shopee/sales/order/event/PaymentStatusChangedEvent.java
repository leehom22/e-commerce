package com.ecommerce.shopee.sales.order.event;

import com.ecommerce.shopee.sales.payment.dto.PaymentStatus;

public record PaymentStatusChangedEvent(
        Long orderId,
        PaymentStatus previousStatus,
        PaymentStatus newStatus) {
}
