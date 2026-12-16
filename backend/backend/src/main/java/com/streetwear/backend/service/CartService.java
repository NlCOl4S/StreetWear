package com.streetwear.backend.service;

import com.streetwear.backend.entity.*;
import com.streetwear.backend.exception.CartItemNotFoundException;
import com.streetwear.backend.exception.InsufficientStockException;
import com.streetwear.backend.exception.ProductVariantNotFoundException;
import com.streetwear.backend.exception.UserNotFoundException;
import com.streetwear.backend.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@AllArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;


    private Cart getOrCreateCartWithLock(String auth0Sub) {
        User user = userRepository.findByAuth0SubWithLock(auth0Sub)
                .orElseThrow(() -> new UserNotFoundException(auth0Sub));

        return cartRepository.findByUserAuth0Sub(auth0Sub)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    private void validateAvailableStock(ProductVariant variant, int requestedQuantity) {

        if (requestedQuantity > variant.getStock()) {
            throw new InsufficientStockException(
                    variant.getId(),
                    requestedQuantity,
                    variant.getStock()
            );
        }
    }

    @Transactional
    public Cart addVariant(String auth0Sub, Long variantId, int quantity) {

        Cart cart = getOrCreateCartWithLock(auth0Sub);

        ProductVariant productVariant = productVariantRepository.findByIdWithLock(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException(variantId));

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductVariant() != null
                        && variantId.equals(item.getProductVariant().getId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            int newQuantity = existingItem.getQuantity() + quantity;

            validateAvailableStock(productVariant, newQuantity);

            existingItem.setQuantity(newQuantity);

        } else {

            validateAvailableStock(productVariant, quantity);

            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductVariant(productVariant);
            newItem.setQuantity(quantity);

            cart.getItems().add(newItem);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart getCart(String auth0Sub) {

        return getOrCreateCartWithLock(auth0Sub);

    }

    @Transactional
    public Cart removeItem(String auth0Sub, Long itemId) {
        Cart cart = getOrCreateCartWithLock(auth0Sub);
        boolean removed = cart.getItems().removeIf(i -> Objects.equals(i.getId(), itemId));
        if (!removed) {
            throw new CartItemNotFoundException(itemId);
        }
        return cartRepository.save(cart);
    }

    @Transactional
    public BigDecimal calculateTotal(String auth0Sub) {
        Cart cart = getOrCreateCartWithLock(auth0Sub);
        BigDecimal total = cart.getItems().stream()
                .map(i -> i.getProductVariant().getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        return total;
    }

    @Transactional
    public Cart updateItemQuantity(String auth0Sub, Long itemId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Cart cart = getOrCreateCartWithLock(auth0Sub);

        CartItem item = cart.getItems().stream()
                .filter(i -> Objects.equals(i.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(itemId));

        Long variantId = item.getProductVariant().getId();

        ProductVariant variant = productVariantRepository.findByIdWithLock(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException(variantId));

        validateAvailableStock(variant, quantity);

        item.setQuantity(quantity);

        return cartRepository.save(cart);
    }

}