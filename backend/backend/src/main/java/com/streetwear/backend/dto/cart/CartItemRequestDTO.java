package com.streetwear.backend.dto.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequestDTO (
        @NotNull @Positive Long productVariantId,
        @NotNull @Positive Integer quantity
){

}
