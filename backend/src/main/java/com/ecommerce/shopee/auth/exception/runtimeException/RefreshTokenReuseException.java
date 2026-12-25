package com.ecommerce.shopee.auth.exception.runtimeException;

public class RefreshTokenReuseException extends RuntimeException {

    public RefreshTokenReuseException(String message) {
        super(message);
    }
}
