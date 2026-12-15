package com.streetwear.backend.exception;

public class EmptyCartException extends RuntimeException {

    public EmptyCartException() {
        super("Cannot create an order with an empty cart");
    }
}