package com.streetwear.backend.mapper;

import com.streetwear.backend.dto.cart.CartItemResponseDTO;
import com.streetwear.backend.dto.cart.CartResponseDTO;
import com.streetwear.backend.entity.Cart;

import java.math.BigDecimal;
import java.util.List;

public class CartMapper {

    public static CartResponseDTO toResponseDTO(Cart cart) {

        List<CartItemResponseDTO> items = cart.getItems()
                .stream()
                .map(item -> {
                    var variant = item.getProductVariant();
                    var product = variant.getProduct();

                    BigDecimal subtotal = product.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

                    return new CartItemResponseDTO(
                            item.getId(),
                            variant.getId(),
                            product.getName(),
                            variant.getColor(),
                            variant.getSize(),
                            product.getPrice(),
                            item.getQuantity(),
                            subtotal
                    );
                })
                .toList();

        return new CartResponseDTO(
                cart.getId(),
                cart.getUser().getCedula(),
                items
        );
    }

}
