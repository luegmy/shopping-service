package com.gage.shopping.service.application.port.in;

import com.gage.shopping.service.domain.model.Cart;
import reactor.core.publisher.Mono;

public interface UpdateItemCartUseCase {
    Mono<Cart> updateItem(String userId, String productId, int quantity);
}
