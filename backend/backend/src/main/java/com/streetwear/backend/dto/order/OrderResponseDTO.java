package com.streetwear.backend.dto.order;

import com.streetwear.backend.enums.OrderStatus;
import com.streetwear.backend.enums.PaymentMethod;
import com.streetwear.backend.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(
        Long id,
        LocalDateTime createdAt,
        OrderStatus status,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        BigDecimal total,
        String shippingAddress,
        List<OrderItemResponseDTO> items
) {

}
