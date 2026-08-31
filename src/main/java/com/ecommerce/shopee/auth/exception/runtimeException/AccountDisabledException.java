package com.ecommerce.shopee.auth.exception.runtimeException;

public class AccountDisabledException extends RuntimeException {

    public AccountDisabledException(String message) {
        super(message);
    }
}