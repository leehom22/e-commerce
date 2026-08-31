package com.ecommerce.shopee.auth.exception.runtimeException;

public class InvalidCredentialsException extends RuntimeException{
    public InvalidCredentialsException(String message){
        super(message);
    }
}
