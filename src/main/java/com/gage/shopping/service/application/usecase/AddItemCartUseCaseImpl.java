package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;
import com.gage.shopping.service.domain.port.in.AddItemCartUseCase;
import com.gage.shopping.service.domain.port.out.CartRepositoryPort;
import com.gage.shopping.service.domain.port.out.ProductHttpClientPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
public class AddItemCartUseCaseImpl implements AddItemCartUseCase {

    private final ProductHttpClientPort productHttpClientPort;
    private final CartRepositoryPort cartRepositoryPort;

    @Override
    public Mono<Cart> addItem(String userId, String productId, int quantity) {
        return productHttpClientPort.getProductById(productId)
                .flatMap(product -> {
                    CartItem newItem = new CartItem(productId, product.name(), quantity, product.price());
                    return cartRepositoryPort.getCart(userId)
                            .defaultIfEmpty(new Cart(userId))
                            .map(cart -> cart.addItem(newItem))
                            .flatMap(cart -> cartRepositoryPort.saveCart(userId, cart).thenReturn(cart));
                });
    }
}
