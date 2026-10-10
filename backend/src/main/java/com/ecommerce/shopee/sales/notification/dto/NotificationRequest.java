package com.ecommerce.shopee.sales.notification.dto;

import com.ecommerce.shopee.sales.notification.type.NotificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest (
    @NotNull Long userId,
    @NotBlank String title,
    @NotBlank String message,
    @NotNull NotificationType type
) {}
