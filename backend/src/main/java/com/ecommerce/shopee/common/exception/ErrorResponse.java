package com.ecommerce.shopee.common.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        boolean success,
        String code,
        int status,
        String message,
        LocalDateTime timestamp) {
}
