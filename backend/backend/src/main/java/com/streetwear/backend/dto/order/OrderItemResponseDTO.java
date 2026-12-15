package com.streetwear.backend.dto.order;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
        String productName,
        String color,
        String size,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {

}
