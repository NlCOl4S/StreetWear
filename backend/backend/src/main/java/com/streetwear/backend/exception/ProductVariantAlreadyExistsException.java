package com.streetwear.backend.exception;

public class ProductVariantAlreadyExistsException extends RuntimeException {

    public ProductVariantAlreadyExistsException(Long productId, String size, String color) {
        super("Product variant already exists for product id: " + productId + ", size: " + size + ", color: " + color);
    }
}