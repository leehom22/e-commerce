package com.ecommerce.shopee.engagement.notification.dto;

import java.time.LocalDateTime;

import com.ecommerce.shopee.engagement.notification.type.NotificationType;

public record NotificationResponse (
    Long id, Long userId, String title, String message,
    NotificationType type, boolean isRead, LocalDateTime createdAt
){}
