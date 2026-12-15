package com.streetwear.backend.controller;

import com.streetwear.backend.dto.order.CheckoutRequestDTO;
import com.streetwear.backend.dto.order.OrderResponseDTO;
import com.streetwear.backend.entity.Order;
import com.streetwear.backend.mapper.OrderMapper;
import com.streetwear.backend.service.OrderService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@AllArgsConstructor

public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDTO> createOrder(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckoutRequestDTO checkoutRequestDTO) {
        Order order = orderService.createOrder(jwt.getSubject(), checkoutRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(OrderMapper.toResponseDTO(order));
    }
}
