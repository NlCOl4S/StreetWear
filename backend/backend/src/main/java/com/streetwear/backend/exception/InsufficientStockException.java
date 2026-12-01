package com.streetwear.backend.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long variantId, int requested, int available) {
        super("Insufficient stock for variant: " + variantId
                + ". Requested: " + requested
                + ", available: " + available);
    }
}