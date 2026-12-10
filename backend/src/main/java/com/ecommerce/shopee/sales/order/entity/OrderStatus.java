package com.ecommerce.shopee.sales.order.entity;

public enum OrderStatus {
    PENDING,
    PAID,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    COMPLETED,
    REFUNDED;

    public boolean canTransitionTo(OrderStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> next == PAID || next == CONFIRMED || next == CANCELLED;
            case PAID -> next == CONFIRMED || next == PROCESSING || next == SHIPPED || next == CANCELLED || next == REFUNDED;
            case CONFIRMED -> next == PROCESSING || next == SHIPPED || next == CANCELLED || next == REFUNDED;
            case PROCESSING -> next == SHIPPED || next == CANCELLED || next == REFUNDED;
            case SHIPPED -> next == DELIVERED || next == COMPLETED || next == REFUNDED;
            case DELIVERED -> next == COMPLETED || next == REFUNDED;
            case COMPLETED -> next == REFUNDED;
            case CANCELLED, REFUNDED -> false;
        };
    }
}
