package com.streetwear.backend.dto.productvariant;

public record ProductVariantResponseDTO(
        Long id,
        Long productId,
        String size,
        String color,
        Integer stock
) {
}
