package com.streetwear.backend.dto.productvariant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProductVariantUpdateStockDTO(
        @NotNull @Min(0) Integer newStock
) {
}
