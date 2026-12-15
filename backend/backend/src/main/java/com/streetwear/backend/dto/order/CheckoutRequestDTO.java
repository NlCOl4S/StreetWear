package com.streetwear.backend.dto.order;

import jakarta.validation.constraints.Size;

public record CheckoutRequestDTO(

        @Size(max = 255, message = "Shipping address cannot exceed 255 characters")
        String shippingAddress

) {
}
