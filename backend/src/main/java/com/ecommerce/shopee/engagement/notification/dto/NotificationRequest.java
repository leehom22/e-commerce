package com.ecommerce.shopee.engagement.notification.dto;

import com.ecommerce.shopee.engagement.notification.type.NotificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest (
    @NotNull Long userId,
    @NotBlank String title,
    @NotBlank String message,
    @NotNull NotificationType type
) {}
