package com.gage.shopping.service.aplication.port;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.port.out.CartEventProducerPort;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.application.usecase.CheckoutCartUseCaseImpl;
import com.gage.shopping.service.domain.exception.CartItemNotEmptyException;
import com.gage.shopping.service.domain.exception.GenericException;
import com.gage.shopping.service.domain.model.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class CheckoutCartUseCaseImplTest extends ShoppingAbstractTest {

    @Mock
    private  CartRepositoryPort cartRepositoryPort;
    @Mock
    private  CartEventProducerPort cartEventProducerPort;

    @InjectMocks
    private CheckoutCartUseCaseImpl checkoutCartUseCase;

    private Cart cart;

    @BeforeEach
    void setUp() throws Exception {
        cart = convertToObject("Cart.json", Cart.class);
    }

    @Test
    void checkoutCartTest(){

        when(cartRepositoryPort.saveCart(anyString(), any(Cart.class))).thenReturn(Mono.just(true));
        when(cartEventProducerPort.publisherCheckoutCart(any())).thenReturn(Mono.empty());
        when(cartRepositoryPort.deleteCart(anyString())).thenReturn(Mono.just(1L));

        StepVerifier.create(checkoutCartUseCase.checkoutCart("user001", cart))
                .verifyComplete();
    }

    @Test
    void checkoutCart_returnError_whenCartIsEmpty(){

        StepVerifier.create(checkoutCartUseCase.checkoutCart("user001", new Cart("")))
                .expectErrorMatches(throwable -> throwable instanceof CartItemNotEmptyException &&
                        throwable.getMessage().equals("the cart cannot be empty."))
                .verify();
    }

    @Test
    void checkoutCart_returnError_whenCartNotSave(){

        when(cartRepositoryPort.saveCart(anyString(), any(Cart.class))).thenReturn(Mono.error(new GenericException("Error al guardar")));

        StepVerifier.create(checkoutCartUseCase.checkoutCart("user001", cart))
                .expectErrorMatches(throwable -> throwable instanceof GenericException &&
                        throwable.getMessage().equals("Error al guardar"))
                .verify();
    }
}
