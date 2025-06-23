package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.application.port.in.UpdateItemCartUseCase;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UpdateItemCartUseCaseImpl implements UpdateItemCartUseCase {

    private final CartRepositoryPort cartRepositoryPort;

    @Override
    public Mono<Cart> updateItem(String userId, String productId, int quantity) {
        return cartRepositoryPort.getCart(userId)
                .flatMap(cart -> {
                    Cart updatedCart = cart.updateQuantity(productId, quantity);
                    return cartRepositoryPort.saveCart(userId, updatedCart).thenReturn(updatedCart);
                });
    }
}
