package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;


import com.gage.shopping.service.domain.mapper.CartMapper;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.OrderCreatedEvent;
import com.gage.shopping.service.application.service.CartService;
import com.gage.shopping.service.infrastructure.adapter.out.messasing.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping ("/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;
    private final KafkaProducerService kafkaProducerService;

    @PostMapping("/order")
    public String createOrder(@RequestBody OrderCreatedEvent event) {
        String orderId = UUID.randomUUID().toString();

        kafkaProducerService.sendOrderCreatedEvent(event);
        return "Orden enviada con ID: " + orderId;
    }

    @PostMapping("/{userId}/items")
    public Mono<ResponseEntity<CartDTO>> addItem(@PathVariable String userId,
                                                 @RequestParam String productId,
                                                 @RequestParam int quantity) {
        return cartService.addItem(userId, productId, quantity)
                .map(cartMapper::toDto)
                .map(cart -> ResponseEntity.status(HttpStatus.CREATED).body(cart))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public Mono<ResponseEntity<CartDTO>> removeItem(@PathVariable String userId,
                                                   @PathVariable String productId) {
        return cartService.removeItem(userId, productId)
                .map(cartMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}")
    public Mono<ResponseEntity<CartDTO>> viewCarts(@PathVariable String userId) {
        return cartService.getCart(userId)
                .map(cartMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PutMapping("/{userId}/items/{productId}")
    public Mono<ResponseEntity<CartDTO>> updateQuantity(@PathVariable String userId,
                                                         @PathVariable String productId,
                                                         @RequestParam int quantity) {
        return cartService.updateItem(userId, productId, quantity)
                .map(cartMapper::toDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
