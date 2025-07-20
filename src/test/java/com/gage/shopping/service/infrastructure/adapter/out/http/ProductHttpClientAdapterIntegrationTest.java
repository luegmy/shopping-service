package com.gage.shopping.service.infrastructure.adapter.out.http;

import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.infrastructure.adapter.out.http.client.ProductHttpClientAdapter;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.*;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(MockitoExtension.class)
class ProductHttpClientAdapterIntegrationTest extends ShoppingAbstractTest {

    private MockWebServer mockWebServer;
    private WebClient webClient;
    private ProductHttpClientAdapter productHttpClientAdapter;

    @Mock
    private CartClientMapper dummyMapper;

    String body = getJsonFromPath("product/product-server-exception.json");

    ProductHttpClientAdapterIntegrationTest() throws Exception {
    }

    @BeforeEach
    void setUp() throws Exception {

        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url("/").toString();

        webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(HttpClient.create().responseTimeout(Duration.ofSeconds(1))))
                .build();

        productHttpClientAdapter = new ProductHttpClientAdapter(webClient, dummyMapper);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void whenGetProductReturns502_thenThrowsErrorGenericException() throws InterruptedException {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(502)
                .addHeader("Content-Type", "application/json")
                .setBody("<HTML>"));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductGenericServerException &&
                                throwable.getMessage().equals("error.product.generic.exception")
                )
                .verify();

        RecordedRequest request = mockWebServer.takeRequest();
        System.out.println("📡 Se solicitó la ruta: " + request.getPath());
        assertEquals("/products/2", request.getPath());
    }

    @Test
    void whenGetProductReturns503_thenThrowsErrorGenericException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(503)
                .addHeader("Content-Type", "application/json")
                .setBody(""));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductGenericServerException &&
                                throwable.getMessage().equals("error.product.generic.exception")
                )
                .verify();
    }

    @Test
    void whenGetProductReturns500_thenThrowsProductInternalServerException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        StepVerifier.create(productHttpClientAdapter.getProductById("1"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductInternalServerException &&
                                throwable.getMessage().equals("Could not connect to the product service.")
                )
                .verify();
    }

    @Test
    void whenGetProductReturns504WithBody_thenThrowsProductTimeoutServerException() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(504)
                .addHeader("Content-Type", "application/json")
                .setBody(body));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductTimeoutServerException &&
                                throwable.getMessage().equals("Could not connect to the product service.")
                )
                .verify();
    }

    @Test
    void whenGetProductReturns504WithoutBody_thenThrowsProductTimeoutServerException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(504)
                .addHeader("Content-Type", "application/json")
                .setBody(""));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductTimeoutServerException &&
                                throwable.getMessage().equals("error.product.generic.exception")
                )
                .verify();
    }

    @Test
    void getProductById_shouldReturnTimeoutException_whenReadTimeoutLong() {
        // Simula una respuesta que nunca llega (se queda esperando)
        mockWebServer.enqueue(new MockResponse()
                .setBodyDelay(2, TimeUnit.SECONDS) // > tiempo de timeout (1s)
                .setBody("{\"id\":\"prod001\",\"name\":\"Producto Prueba\"}") // da igual, nunca llega
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(productHttpClientAdapter.getProductById("prod001"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductTimeoutClientException &&
                                throwable.getMessage().contains("error.product.timeout.exception")
                )
                .verify();
    }

    @Test
    void getProductById_shouldReturnErrorClientException() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody(body)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(productHttpClientAdapter.getProductById("prod001"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductGenericClientException &&
                                ((ProductGenericClientException) throwable).getStatus().equals(HttpStatus.NOT_FOUND)
                )
                .verify();
    }
}
