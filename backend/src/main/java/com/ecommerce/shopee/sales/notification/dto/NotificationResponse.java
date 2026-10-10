package com.ecommerce.shopee.sales.notification.dto;

import java.time.LocalDateTime;

import com.ecommerce.shopee.sales.notification.type.NotificationType;

public record NotificationResponse (
    Long id, Long userId, String title, String message,
    NotificationType type, boolean isRead, LocalDateTime createdAt
){}
