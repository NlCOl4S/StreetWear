package com.streetwear.backend.controller;

import com.streetwear.backend.dto.cart.CartItemRequestDTO;
import com.streetwear.backend.dto.cart.CartResponseDTO;
import com.streetwear.backend.entity.Cart;
import com.streetwear.backend.mapper.CartMapper;
import com.streetwear.backend.service.CartService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/cart")
@AllArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/me")
    public ResponseEntity<CartResponseDTO> getCart(@AuthenticationPrincipal Jwt jwt) {
        Cart cart = cartService.getCart(jwt.getSubject());

        return ResponseEntity.ok(CartMapper.toResponseDTO(cart));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addVariant(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CartItemRequestDTO cartItemRequestDTO) {
        Cart cart = cartService.addVariant(jwt.getSubject(), cartItemRequestDTO.productVariantId(), cartItemRequestDTO.quantity());

        return ResponseEntity.ok(CartMapper.toResponseDTO(cart));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDTO> removeItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId) {
        Cart cart = cartService.removeItem(jwt.getSubject(), itemId);

        return ResponseEntity.ok(CartMapper.toResponseDTO(cart));
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotal(@AuthenticationPrincipal Jwt jwt) {
        BigDecimal total =  cartService.calculateTotal(jwt.getSubject());

        return ResponseEntity.ok(total);
    }

    @PatchMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateItemQuantity(@AuthenticationPrincipal Jwt jwt, @PathVariable Long itemId, @RequestParam int quantity) {
        Cart cart = cartService.updateItemQuantity(jwt.getSubject(), itemId, quantity);

        return ResponseEntity.ok(CartMapper.toResponseDTO(cart));
    }

}