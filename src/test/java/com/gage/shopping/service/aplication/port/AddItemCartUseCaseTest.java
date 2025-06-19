package com.gage.shopping.service.aplication.port;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.application.port.out.ProductHttpClientPort;
import com.gage.shopping.service.application.usecase.AddItemCartUseCaseImpl;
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
class AddItemCartUseCaseTest extends ShoppingAbstractTest {

    @Mock
    private ProductHttpClientPort productHttpClientPort;
    @Mock
    private CartRepositoryPort cartRepositoryPort;

    @InjectMocks
    private AddItemCartUseCaseImpl addItemCartUseCase;

    private Product product;

    @BeforeEach
    void setUp() throws Exception {
        product = convertToObject("Product.json", Product.class);
    }

    @Test
    void addItemTest() {

        when(productHttpClientPort.getProductById(anyString())).thenReturn(Mono.just(product));
        when(cartRepositoryPort.getCart(anyString())).thenReturn(Mono.just(new Cart("user001")));
        when(cartRepositoryPort.saveCart(anyString(), any(Cart.class))).thenReturn(Mono.just(true));

        Mono<Cart> result = addItemCartUseCase.addItem("user001", "123", 2);

        StepVerifier.create(result)
                .assertNext(cart -> {
                    assertThat(cart.userId()).isEqualTo("user001");
                    assertThat(cart.items()).hasSize(1);
                    CartItem item = cart.items().get(0);
                    assertThat(item.productId()).isEqualTo("123");
                    assertThat(item.productName()).isEqualTo("product01");
                    assertThat(item.quantity()).isEqualTo(2);
                    assertThat(item.price()).isEqualTo(BigDecimal.valueOf(109.95));
                    assertThat(cart.total()).isEqualByComparingTo(BigDecimal.valueOf(219.90));
                })
                .verifyComplete();
    }

}
