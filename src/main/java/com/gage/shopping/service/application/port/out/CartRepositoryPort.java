package com.gage.shopping.service.application.port.out;

import com.gage.shopping.service.domain.model.Cart;
import reactor.core.publisher.Mono;

public interface CartRepositoryPort {
    Mono<Boolean> saveCart(String userId, Cart cart);
    Mono<Cart> getCart(String userId);
    Mono<Long> deleteCart(String userId);
}
