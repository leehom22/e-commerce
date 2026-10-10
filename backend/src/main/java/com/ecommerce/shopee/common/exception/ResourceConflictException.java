package com.ecommerce.shopee.common.exception;

public class ResourceConflictException extends RuntimeException{
    public ResourceConflictException (String message) {
        super(message);
    }
}
