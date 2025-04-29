package com.gage.shopping.service.domain.port.in;

import com.gage.shopping.service.domain.model.Cart;
import reactor.core.publisher.Mono;

public interface CheckoutCartUseCase {
    Mono<Void> checkoutCart(String userId, Cart cart);
}
