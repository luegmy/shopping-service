package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;


import com.gage.shopping.service.application.service.CartService;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.mapper.CartRestMapper;
import com.gage.shopping.service.infrastructure.adapter.out.messasging.producer.CartEventProducerAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartRestMapper cartMapper;
    private final CartEventProducerAdapter cartEventProducerAdapter;


    @PostMapping("/{userId}/items")
    public Mono<ResponseEntity<CartDTO>> addItem(@PathVariable String userId,
                                                 @RequestParam String productId,
                                                 @RequestParam int quantity) {
        return cartService.addItem(userId, productId, quantity)
                .map(cartMapper::toCartDto)
                .map(cart -> ResponseEntity.status(HttpStatus.CREATED).body(cart));
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public Mono<ResponseEntity<CartDTO>> removeItem(@PathVariable String userId,
                                                    @PathVariable String productId) {
        return cartService.removeItem(userId, productId)
                .map(cartMapper::toCartDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}")
    public Mono<ResponseEntity<CartDTO>> viewCarts(@PathVariable String userId) {
        return cartService.getCart(userId)
                .map(cartMapper::toCartDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PutMapping("/{userId}/items/{productId}")
    public Mono<ResponseEntity<CartDTO>> updateQuantity(@PathVariable String userId,
                                                        @PathVariable String productId,
                                                        @RequestParam int quantity) {
        return cartService.updateItem(userId, productId, quantity)
                .map(cartMapper::toCartDto)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PostMapping("/{userId}/checkout")
    public Mono<ResponseEntity<Void>> checkout(@PathVariable String userId,
                                               @RequestBody CartDTO cartDTO) {
        return cartService.checkoutCart(userId, cartMapper.toCart(cartDTO))
                .thenReturn(ResponseEntity.accepted().build());
    }
}
