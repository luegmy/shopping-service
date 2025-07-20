package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;


import com.gage.shopping.service.application.service.CartService;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.AddItemRequest;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.mapper.CartRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartRestMapper cartMapper;


    @PostMapping("/{userId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CartDTO> addItem(@PathVariable String userId,
                                 @Valid @RequestBody AddItemRequest request) {
        return cartService.addItem(userId, request.productId(), request.quantity())
                        .map(cartMapper::toCartDto);
    }

    @DeleteMapping("/{userId}/items/{productId}")
    public Mono<CartDTO> removeItem(@PathVariable String userId,
                                    @PathVariable String productId) {
        return cartService.removeItem(userId, productId)
                .map(cartMapper::toCartDto);
    }

    @GetMapping("/{userId}")
    public Mono<CartDTO> viewCarts(@PathVariable String userId) {
        return cartService.getCart(userId)
                .map(cartMapper::toCartDto);
    }

    @PutMapping("/{userId}/items/{productId}")
    public Mono<CartDTO> updateQuantity(@PathVariable String userId,
                                        @PathVariable String productId,
                                        @RequestParam int quantity) {
        return cartService.updateItem(userId, productId, quantity)
                .map(cartMapper::toCartDto);
    }

    @PostMapping("/{userId}/checkout")
    public Mono<Void> checkout(@PathVariable String userId,
                               @RequestBody CartDTO cartDTO) {
        return cartService.checkoutCart(userId, cartMapper.toCart(cartDTO));
    }
}
