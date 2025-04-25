package com.gage.shopping.service.domain.port.in;

import com.gage.shopping.service.domain.model.Cart;
import reactor.core.publisher.Mono;

public interface RemoveItemCartUseCase {
    Mono<Cart> removeItem(String userId, String productId);

}
