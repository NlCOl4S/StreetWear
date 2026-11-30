package com.streetwear.backend.dto.productvariant;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductVariantIncreaseStockDTO(
        @NotNull @Positive Integer quantityToAdd
) {
}
