package com.gage.shopping.service.aplication.port;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.application.usecase.UpdateItemCartUseCaseImpl;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;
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
class UpdateItemCartUseCaseTest extends ShoppingAbstractTest {

    @Mock
    private CartRepositoryPort cartRepositoryPort;

    @InjectMocks
    private UpdateItemCartUseCaseImpl updateItemCartUseCase;

    private Cart cart;

    @BeforeEach
    void setUp() throws Exception {
        cart = convertToObject("Cart.json", Cart.class);
    }

    @Test
    void updateItemTest() {

        when(cartRepositoryPort.getCart(anyString())).thenReturn(Mono.just(cart));
        when(cartRepositoryPort.saveCart(anyString(), any(Cart.class))).thenReturn(Mono.just(true));

        Mono<Cart> result = updateItemCartUseCase.updateItem("user001", "123", 4);

        StepVerifier.create(result)
                .assertNext(carts -> {
                    assertThat(carts.items()).hasSize(1);
                    CartItem item = carts.items().get(0);
                    assertThat(item.productId()).isEqualTo("123");
                    assertThat(item.quantity()).isEqualTo(4);
                    assertThat(item.price()).isEqualTo(BigDecimal.valueOf(109.95));
                    assertThat(carts.total()).isEqualByComparingTo(BigDecimal.valueOf(439.80));
                })
                .verifyComplete();
    }


}
