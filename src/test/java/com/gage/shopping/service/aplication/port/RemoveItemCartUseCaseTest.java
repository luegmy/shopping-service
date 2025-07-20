package com.gage.shopping.service.aplication.port;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.application.port.out.ProductHttpClientPort;
import com.gage.shopping.service.application.usecase.AddItemCartUseCaseImpl;
import com.gage.shopping.service.application.usecase.RemoveItemCartUseCaseImpl;
import com.gage.shopping.service.domain.exception.CartNotFoundException;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;
import com.gage.shopping.service.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class RemoveItemCartUseCaseTest extends ShoppingAbstractTest {

    @Mock
    private CartRepositoryPort cartRepositoryPort;

    @InjectMocks
    private RemoveItemCartUseCaseImpl removeItemCartUseCase;

    private Cart cart;

    @BeforeEach
    void setUp() throws Exception {
        cart = convertToObject("Cart.json", Cart.class);
    }


    @Test
    void removeItemTest() {

        when(cartRepositoryPort.getCart(anyString())).thenReturn(Mono.just(cart));
        when(cartRepositoryPort.saveCart(anyString(), any(Cart.class))).thenReturn(Mono.just(true));

        Mono<Cart> result = removeItemCartUseCase.removeItem("user001", "123");

        StepVerifier.create(result)
                .assertNext(carts -> {
                    assertThat(carts.items()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    void removeItem_whenNotFoundCart() {

        when(cartRepositoryPort.getCart(anyString())).thenReturn(Mono.empty());

        Mono<Cart> result = removeItemCartUseCase.removeItem("user001", "123");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof CartNotFoundException &&
                        throwable.getMessage().equals("error.cart.no.found"))
                .verify();
    }


}
