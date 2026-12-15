package com.streetwear.backend.mapper;

import com.streetwear.backend.dto.order.OrderItemResponseDTO;
import com.streetwear.backend.dto.order.OrderResponseDTO;
import com.streetwear.backend.entity.Order;
import com.streetwear.backend.entity.OrderItem;

public class OrderMapper {

    public static OrderItemResponseDTO toItemResponseDTO(OrderItem item) {
        return new OrderItemResponseDTO(
                item.getProductName(),
                item.getColor(),
                item.getSize(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }

    public static OrderResponseDTO toResponseDTO(Order order) {
        return new OrderResponseDTO(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getPaymentMethod(),
                order.getTotal(),
                order.getShippingAddress(),
                order.getItems().stream()
                        .map(OrderMapper::toItemResponseDTO)
                        .toList()
        );
    }
}
