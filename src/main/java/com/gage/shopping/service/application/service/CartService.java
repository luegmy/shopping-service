package com.gage.shopping.service.application.service;

import com.gage.shopping.service.application.port.in.*;
import com.gage.shopping.service.domain.model.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CartService implements AddItemCartUseCase, UpdateItemCartUseCase, RemoveItemCartUseCase, ViewCartUseCase, CheckoutCartUseCase {

    private final AddItemCartUseCase addItemCartUseCase;
    private final UpdateItemCartUseCase updateItemCartUseCase;
    private final RemoveItemCartUseCase removeItemCartUseCase;
    private final ViewCartUseCase viewCartUseCase;
    private final CheckoutCartUseCase checkoutCartUseCase;

    @Override
    public Mono<Cart> addItem(String userId, String productId, int quantity) {
        return addItemCartUseCase.addItem(userId, productId, quantity);
    }

    @Override
    public Mono<Cart> removeItem(String userId, String productId) {
        return removeItemCartUseCase.removeItem(userId, productId);
    }

    @Override
    public Mono<Cart> updateItem(String userId, String productId, int quantity) {
        return updateItemCartUseCase.updateItem(userId, productId, quantity);
    }

    @Override
    public Mono<Cart> getCart(String userId) {
        return viewCartUseCase.getCart(userId);
    }

    @Override
    public Mono<Void> checkoutCart(String userId, Cart cart) {
        return checkoutCartUseCase.checkoutCart(userId, cart);
    }
}
