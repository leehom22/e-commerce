package com.ecommerce.shopee.auth.exception.runtimeException;

public class InvalidRefreshTokenException extends RuntimeException {

    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
