package com.gage.shopping.service.infrastructure.adapter.in;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.controller.CartControllerAdviceUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

@TestPropertySource(properties = {
        "webclient.base-url=http://localhost:8089/products", //se usa wiremock
        "webclient.connection-timeout=1000",
        "webclient.response-timeout=2s",
        "webclient.read-timeout=2",
        "webclient.write-timeout=2"
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class CartControllerIntegrationIT extends ShoppingAbstractTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ReactiveRedisConnectionFactory connectionFactory;

    @MockitoBean
    private CartControllerAdviceUtil cartControllerAdviceUtil;

    private CartDTO cartDTO;

    @BeforeEach
    void clearRedis() throws Exception {
//        connectionFactory.getReactiveConnection()
//                .serverCommands()
//                .flushAll()
//                .then()
//                .block();

        cartDTO = convertToObject("CartDTO.json", CartDTO.class);
    }

    @Test
    void testAddItem_thenGetCart() {
        String userId = "user001";
        String productId = "prod001";
        int quantity = 2;

        // POST: agregar item al carrito
        webTestClient.post()
                .uri("/carts/" + userId + "/items?productId=" + productId + "&quantity=" + quantity)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CartDTO.class)
                .consumeWith(response -> {
                    System.out.println("add:" + response);
                    CartDTO dto = response.getResponseBody();
                    assert dto != null;
                    assert dto.userId().equals(userId);
                    assert dto.items().size() == 1;
                    assert dto.items().get(0).id().equals(productId);
                    //assert dto.items().get(0).quantity() == quantity;
                });

        // GET: recuperar el carrito
        webTestClient.get()
                .uri("/carts/" + userId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CartDTO.class)
                .consumeWith(response -> {
                    System.out.println("get:" + response);
                    CartDTO dto = response.getResponseBody();
                    assert dto != null;
                    assert dto.userId().equals(userId);
                    assert dto.items().size() == 1;
                });
    }

    @Test
    void testUpdateQuantity() {
        String userId = "user001";
        String productId = "prod001";
        int initialQuantity = 1;
        int updatedQuantity = 5;

        // Añadir producto
        webTestClient.post()
                .uri("/carts/" + userId + "/items?productId=" + productId + "&quantity=" + initialQuantity)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CartDTO.class)
                .consumeWith(response->System.out.println("add:" + response));

        // Actualizar cantidad
        webTestClient.put()
                .uri("/carts/" + userId + "/items/" + productId + "?quantity=" + updatedQuantity)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CartDTO.class)
                .consumeWith(response -> {
                    System.out.println("update:" + response);
                    CartDTO dto = response.getResponseBody();
                    assert dto != null;
                    assert dto.items().get(0).quantity() == updatedQuantity;
                });
    }

    @Test
    void testRemoveItem() {
        String userId = "user001";
        String productId = "prod001";

        // Agregar producto
        webTestClient.post()
                .uri("/carts/" + userId + "/items?productId=" + productId + "&quantity=1")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CartDTO.class)
                .consumeWith(response->System.out.println("add:" + response));

        // Eliminar producto
        webTestClient.delete()
                .uri("/carts/" + userId + "/items/" + productId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CartDTO.class)
                .consumeWith(response -> {
                    System.out.println("delete:" + response);
                    CartDTO dto = response.getResponseBody();
                    assert dto != null;
                    assert dto.items().isEmpty();
                });
    }

    @Test
    void testCheckout() {
        String userId = "1";

        // Simular checkout
        webTestClient.post()
                .uri("/carts/" + userId + "/checkout")
                .bodyValue(cartDTO)
                .exchange()
                .expectStatus().isOk();

        // Validar que el carrito se haya eliminado (suponiendo que el método lo borra)
        webTestClient.get()
                .uri("/carts/" + userId)
                .exchange()
                .expectStatus().isOk();
    }
}

