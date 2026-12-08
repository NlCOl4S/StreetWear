package com.streetwear.backend.dto.cart;

import java.math.BigDecimal;

public record CartItemResponseDTO(
        Long id,
        Long productVariantId,
        String productName,
        String color,
        String size,
        BigDecimal price,
        int quantity,
        BigDecimal subtotal
) {
}