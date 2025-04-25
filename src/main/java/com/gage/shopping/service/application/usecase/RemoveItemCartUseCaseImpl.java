package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.domain.exception.CartNotFoundException;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.port.in.RemoveItemCartUseCase;
import com.gage.shopping.service.domain.port.out.CartRepositoryPort;
import com.gage.shopping.service.infrastructure.util.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RemoveItemCartUseCaseImpl implements RemoveItemCartUseCase {

    private final CartRepositoryPort cartRepositoryPort;

    @Override
    public Mono<Cart> removeItem(String userId, String productId) {
        return cartRepositoryPort.getCart(userId)
                .switchIfEmpty(Mono.error(new CartNotFoundException(ErrorCode.CART_NOT_FOUND, HttpStatus.NOT_FOUND)))
                .map(cart -> cart.deleteItem(productId))
                .flatMap(cart -> cartRepositoryPort.saveCart(userId, cart).thenReturn(cart));
    }
}
