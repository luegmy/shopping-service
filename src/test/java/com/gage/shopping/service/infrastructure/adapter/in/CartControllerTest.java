package com.gage.shopping.service.infrastructure.adapter.in;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.service.CartService;
import com.gage.shopping.service.domain.model.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;


import java.util.Objects;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class CartControllerTest extends ShoppingAbstractTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CartService cartService;

    private Cart cart;

    @BeforeEach
    void setUp() throws Exception {
        cart = convertToObject("Cart.json", Cart.class);
    }

    @Test
    void addItem_shouldReturnCreatedCart() {

        when(cartService.addItem(anyString(),anyString(),anyInt())).thenReturn(Mono.just(cart));

        webTestClient.post()
                .uri("/carts/{userId}/items?productId=123&quantity=2", "user001")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("user001")
                .jsonPath("$.items[0].id").isEqualTo("123")
                .jsonPath("$.items[0].name").isEqualTo("product01")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void removeItem_shouldReturnUpdatedCart() {
        when(cartService.removeItem(anyString(), anyString())).thenReturn(Mono.just(cart));

        webTestClient.delete()
                .uri("/carts/{userId}/items/{productId}", "user001", "124")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("user001")
                .jsonPath("$.items[0].id").isEqualTo("123")
                .jsonPath("$.items[0].name").isEqualTo("product01")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void updateQuantity_shouldReturnUpdatedCart() {
        when(cartService.updateItem(anyString(), anyString(), anyInt())).thenReturn(Mono.just(cart));

        webTestClient.put()
                .uri("/carts/{userId}/items/{productId}?quantity=3", "user001", "123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("user001")
                .jsonPath("$.items[0].id").isEqualTo("123")
                .jsonPath("$.items[0].name").isEqualTo("product01")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void checkout_shouldReturnAccepted() {
        when(cartService.checkoutCart(eq("user001"), any(Cart.class))).thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/carts/{userId}/checkout", "user001")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cart)
                .exchange()
                .expectStatus().isOk();
    }



}
