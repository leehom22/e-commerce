package com.ecommerce.shopee.auth.exception.runtimeException;

public class ExpiredRefreshTokenException extends InvalidRefreshTokenException {

    public ExpiredRefreshTokenException(String message) {
        super(message);
    }
}
