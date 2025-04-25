package com.gage.shopping.service.application.service;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.port.in.AddItemCartUseCase;
import com.gage.shopping.service.domain.port.in.RemoveItemCartUseCase;
import com.gage.shopping.service.domain.port.in.UpdateItemCartUseCase;
import com.gage.shopping.service.domain.port.in.ViewCartUseCase;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CartService implements AddItemCartUseCase, UpdateItemCartUseCase, RemoveItemCartUseCase, ViewCartUseCase {

    private final AddItemCartUseCase addItemCartUseCase;
    private final UpdateItemCartUseCase updateItemCartUseCase;
    private final RemoveItemCartUseCase removeItemCartUseCase;
    private final ViewCartUseCase viewCartUseCase;

    @Override
    public Mono<Cart> addItem(String userId, String productId, int quantity) {
        return addItemCartUseCase.addItem(userId,productId,quantity);
    }

    @Override
    public Mono<Cart> removeItem(String userId, String productId) {
        return removeItemCartUseCase.removeItem(userId,productId);
    }

    @Override
    public Mono<Cart> updateItem(String userId, String productId, int quantity) {
        return updateItemCartUseCase.updateItem(userId,productId,quantity);
    }

    @Override
    public Mono<Cart> getCart(String userId) {
        return viewCartUseCase.getCart(userId);
    }
}
