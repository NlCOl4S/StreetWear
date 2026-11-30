package com.streetwear.backend.dto.cart;

import java.util.List;

public record CartResponseDTO (
        Long id,
        String cedula,
        List<CartItemResponseDTO> items
){

}
