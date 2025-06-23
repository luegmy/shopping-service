package com.gage.shopping.service.application.port.in;

import com.gage.shopping.service.domain.model.Cart;
import reactor.core.publisher.Mono;

public interface AddItemCartUseCase {
    Mono<Cart> addItem(String userId, String productId, int quantity);
}
