package com.streetwear.backend.exception;

public class InvalidShippingAddressException extends RuntimeException {

    public InvalidShippingAddressException() {
        super("Shipping address is required");
    }
}