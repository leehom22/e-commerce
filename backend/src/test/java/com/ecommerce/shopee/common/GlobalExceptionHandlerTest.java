package com.ecommerce.shopee.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import com.ecommerce.shopee.auth.exception.runtimeException.ExpiredRefreshTokenException;
import com.ecommerce.shopee.auth.exception.runtimeException.InvalidRefreshTokenException;
import com.ecommerce.shopee.common.exception.ErrorResponse;
import com.ecommerce.shopee.sales.payment.exception.InvalidPaymentTransitionException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void invalidRefreshTokenReturnsStableUnauthorizedError() {
        var response = handler.handleInvalidRefreshToken(new InvalidRefreshTokenException("Invalid refresh token"));

        assertEquals(401, response.getStatusCode().value());
        assertError(response.getBody(), "INVALID_REFRESH_TOKEN", 401);
    }

    @Test
    void expiredRefreshTokenHasDistinctErrorCode() {
        var response = handler.handleExpiredRefreshToken(new ExpiredRefreshTokenException("Refresh token expired"));

        assertEquals(401, response.getStatusCode().value());
        assertError(response.getBody(), "REFRESH_TOKEN_EXPIRED", 401);
    }

    @Test
    void invalidPaymentTransitionReturnsConflictError() {
        var response = handler.handleInvalidPaymentTransition(
                new InvalidPaymentTransitionException("Invalid payment transition"));

        assertEquals(409, response.getStatusCode().value());
        assertError(response.getBody(), "INVALID_PAYMENT_TRANSITION", 409);
    }

    @Test
    void unexpectedExceptionReturnsSafeInternalError() {
        var response = handler.handleUnexpectedException(new IllegalStateException("sensitive details"));

        assertEquals(500, response.getStatusCode().value());
        assertError(response.getBody(), "INTERNAL_SERVER_ERROR", 500);
        assertEquals("An unexpected error occurred", response.getBody().message());
    }

    private void assertError(ErrorResponse body, String code, int status) {
        assertNotNull(body);
        assertFalse(body.success());
        assertEquals(code, body.code());
        assertEquals(status, body.status());
        assertNotNull(body.timestamp());
    }
}
