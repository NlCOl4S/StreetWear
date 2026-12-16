package com.streetwear.backend.service;

import com.streetwear.backend.dto.order.CheckoutRequestDTO;
import com.streetwear.backend.entity.*;
import com.streetwear.backend.enums.OrderStatus;
import com.streetwear.backend.enums.PaymentMethod;
import com.streetwear.backend.enums.PaymentStatus;
import com.streetwear.backend.exception.*;
import com.streetwear.backend.repository.CartRepository;
import com.streetwear.backend.repository.OrderRepository;
import com.streetwear.backend.repository.ProductVariantRepository;
import com.streetwear.backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order createOrder(String auth0Sub, CheckoutRequestDTO request) {

        User user = userRepository.findByAuth0SubWithLock(auth0Sub)
                .orElseThrow(() -> new UserNotFoundException(auth0Sub));

        Cart cart = cartRepository.findByUserAuth0SubWithLock(auth0Sub)
                .orElseThrow(EmptyCartException::new);

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
        }

        String shippingAddress = request.shippingAddress();

        if (shippingAddress == null || shippingAddress.isBlank()) {
            shippingAddress = cart.getUser().getDireccion();
        }
        if (shippingAddress == null || shippingAddress.isBlank()) {
            throw new InvalidShippingAddressException();
        }

        if (cart.getItems().stream().anyMatch(item -> item.getProductVariant() == null)) {
            throw new IllegalStateException("Cart contains an item without a product variant");
        }

        List<CartItem> cartItems = cart.getItems().stream().sorted(Comparator.comparing(item -> item.getProductVariant().getId())).toList();

        List<ProductVariant> lockedVariants = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            ProductVariant variant = productVariantRepository.findByIdWithLock(cartItem.getProductVariant().getId())
                    .orElseThrow(() -> new ProductVariantNotFoundException(cartItem.getProductVariant().getId()));

            lockedVariants.add(variant);
        }

        for (CartItem cartItem : cartItems) {

            Long variantId = cartItem.getProductVariant().getId();

            ProductVariant variant = lockedVariants.stream().filter(v -> v.getId().equals(variantId)).findFirst().orElseThrow(() -> new ProductVariantNotFoundException(variantId));

            if (variant.getStock() < cartItem.getQuantity()) {
                throw new InsufficientStockException(variantId, cartItem.getQuantity(), variant.getStock());
            }

        }

        BigDecimal total = cart.getItems().stream().map(i -> i.getProductVariant().getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);

        for (CartItem cartItem : cartItems) {

            Long variantId = cartItem.getProductVariant().getId();

            ProductVariant variant = lockedVariants.stream().filter(v -> v.getId().equals(variantId)).findFirst().orElseThrow(() -> new ProductVariantNotFoundException(variantId));

            int updateStock = variant.getStock() - cartItem.getQuantity();

            variant.setStock(updateStock);

        }

        Order order = new Order();

        order.setUser(cart.getUser());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.SIMULATED);
        order.setPaymentMethod(PaymentMethod.SIMULATED);
        order.setTotal(total);
        order.setShippingAddress(shippingAddress);

        for (CartItem cartItem : cartItems) {

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProductName(cartItem.getProductVariant().getProduct().getName());
            orderItem.setColor(cartItem.getProductVariant().getColor());
            orderItem.setSize(cartItem.getProductVariant().getSize());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(cartItem.getProductVariant().getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItem.setUnitPrice(cartItem.getProductVariant().getProduct().getPrice());
            order.getItems().add(orderItem);
        }

        orderRepository.save(order);
        cart.getItems().clear();

        return order;

    }

    @Transactional(readOnly = true)
    public List<Order> getMyOrders(String auth0Sub) {
        return orderRepository.findByUserAuth0SubOrderByCreatedAtDesc(auth0Sub);
    }
}
