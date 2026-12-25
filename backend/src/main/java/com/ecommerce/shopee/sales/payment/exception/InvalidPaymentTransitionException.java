package com.ecommerce.shopee.sales.payment.exception;

import com.ecommerce.shopee.common.exception.ResourceConflictException;

public class InvalidPaymentTransitionException extends ResourceConflictException {

    public InvalidPaymentTransitionException(String message) {
        super(message);
    }
}
