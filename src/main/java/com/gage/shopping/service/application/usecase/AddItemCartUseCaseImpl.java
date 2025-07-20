package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.application.port.in.AddItemCartUseCase;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.application.port.out.ProductHttpClientPort;
import com.gage.shopping.service.domain.exception.CartValidationException;
import com.gage.shopping.service.domain.exception.ProductNotFoundException;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;
import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import com.gage.shopping.service.infrastructure.util.ErrorMessageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class AddItemCartUseCaseImpl implements AddItemCartUseCase {

    private final ProductHttpClientPort productHttpClientPort;
    private final CartRepositoryPort cartRepositoryPort;

    @Override
    public Mono<Cart> addItem(String userId, String productId, int quantity) {

        Mono<Cart> cartMono = getOrCreateCart(userId);

        Mono<CartItem> cartItemMono = productHttpClientPort.getProductById(productId)
                .map(product -> buildCartItem(product, quantity))
                .switchIfEmpty(Mono.error(new ProductNotFoundException(CategoryErrorType.CART_PRODUCT_NOT_FOUND)));

        return Mono.zip(cartMono, cartItemMono)
                .flatMap(tuple -> {
                    Cart cart = tuple.getT1().addItem(tuple.getT2());
                    return cartRepositoryPort.saveCart(userId, cart).thenReturn(cart);
                });
    }

    private Mono<Cart> getOrCreateCart(String userId) {
        return cartRepositoryPort.getCart(userId)
                .defaultIfEmpty(new Cart(userId));
    }

    private CartItem buildCartItem(Product product, int quantity) {
        return new CartItem(product.id(), product.name(), quantity, product.price());
    }


}
