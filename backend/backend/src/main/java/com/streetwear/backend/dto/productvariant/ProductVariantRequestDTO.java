package com.streetwear.backend.dto.productvariant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductVariantRequestDTO(
        @NotBlank String size,
        @NotBlank String color,
        @NotNull @Min(0) Integer stock
) {
}
