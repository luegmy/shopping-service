package com.gage.shopping.service.infrastructure.adapter.in;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.application.service.CartService;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.infrastructure.adapter.in.rest.controller.CartController;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.AddItemRequest;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.mapper.CartRestMapper;
import com.gage.shopping.service.infrastructure.adapter.in.rest.controller.CartControllerAdviceUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@Import(CartControllerAdviceUtil.class)
@ExtendWith(SpringExtension.class)
@WebFluxTest(controllers = CartController.class)
class CartControllerTest extends ShoppingAbstractTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private CartRestMapper cartRestMapper;


    private Cart cart;
    private CartDTO cartDTO;

    @BeforeEach
    void setUp() throws Exception {
        cart = convertToObject("Cart.json", Cart.class);
        cartDTO = convertToObject("CartDTO.json", CartDTO.class);
    }

    @Test
    void addItem_shouldReturnCreatedCart() {

        AddItemRequest request=new AddItemRequest("123",2);
        when(cartRestMapper.toCartDto(any())).thenReturn(cartDTO);
        when(cartService.addItem(anyString(), anyString(), anyInt())).thenReturn(Mono.just(cart));

        webTestClient.post()
                .uri("/carts/{userId}/items", "1")
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("1")
                .jsonPath("$.items[0].id").isEqualTo("1")
                .jsonPath("$.items[0].name").isEqualTo("Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void removeItem_shouldReturnUpdatedCart() {

        when(cartRestMapper.toCartDto(any())).thenReturn(cartDTO);
        when(cartService.removeItem(anyString(), anyString())).thenReturn(Mono.just(cart));

        webTestClient.delete()
                .uri("/carts/{userId}/items/{productId}", "1", "124")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("1")
                .jsonPath("$.items[0].id").isEqualTo("1")
                .jsonPath("$.items[0].name").isEqualTo("Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops")
                .jsonPath("$.items[0].quantity").isEqualTo(2);
    }

    @Test
    void updateQuantity_shouldReturnUpdatedCart() {

        when(cartRestMapper.toCartDto(any())).thenReturn(cartDTO);
        when(cartService.updateItem(anyString(), anyString(), anyInt())).thenReturn(Mono.just(cart));

        webTestClient.put()
                .uri("/carts/{userId}/items/{productId}?quantity=3", "user001", "123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("1")
                .jsonPath("$.items[0].id").isEqualTo("1")
                .jsonPath("$.items[0].name").isEqualTo("Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops")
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
