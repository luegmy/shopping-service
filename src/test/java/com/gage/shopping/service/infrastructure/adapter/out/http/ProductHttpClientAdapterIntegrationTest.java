package com.gage.shopping.service.infrastructure.adapter.out.http;

import com.gage.shopping.service.domain.exception.ShoppingProductTimeoutException;
import com.gage.shopping.service.infrastructure.adapter.out.http.client.ProductHttpClientAdapter;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductInternalServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductServiceException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductTimeoutException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductTimeoutServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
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


@ExtendWith(MockitoExtension.class)
class ProductHttpClientAdapterIntegrationTest {

    private MockWebServer mockWebServer;
    private WebClient webClient;
    private ProductHttpClientAdapter productHttpClientAdapter;

    @Mock
    private CartClientMapper dummyMapper;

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
    void whenGetProductReturns503_thenThrowsErrorGenericException() {

        String errorBody = """
                {
                  "data": "Internal Server Error",
                  "notifications": {
                    "code": "503",
                    "message": "Internal error",
                    "plainMessage": "Unexpected failure",
                    "action": "Try again",
                    "uuid": "abc-123",
                    "timestamp": "2024-01-01T00:00:00Z",
                    "severity": "HIGH",
                    "category": "SERVER"
                  }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(503)
                .addHeader("Content-Type", "application/json")
                .setBody(errorBody));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductServiceException &&
                                ((ProductServiceException) throwable).getStatus().equals(HttpStatus.INTERNAL_SERVER_ERROR)
                )
                .verify();
    }

    @Test
    void whenGetProductReturns500_thenThrowsProductInternalServerException() {
        String errorBody = """
                {
                  "data": "Internal Server Error",
                  "notifications": {
                    "code": "500",
                    "message": "Internal error",
                    "plainMessage": "Unexpected failure",
                    "action": "Try again",
                    "uuid": "abc-123",
                    "timestamp": "2024-01-01T00:00:00Z",
                    "severity": "HIGH",
                    "category": "SERVER"
                  }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .addHeader("Content-Type", "application/json")
                .setBody(errorBody));

        StepVerifier.create(productHttpClientAdapter.getProductById("1"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductInternalServerException &&
                                ((ProductInternalServerException) throwable).getStatus().equals(HttpStatus.INTERNAL_SERVER_ERROR) &&
                                throwable.getMessage().equals("Unexpected failure")
                )
                .verify();
    }

    @Test
    void whenGetProductReturns504_thenThrowsProductTimeoutServerException() {
        String errorBody = """
                {
                  "data": "Timeout error",
                  "notifications": {
                    "code": "504",
                    "message": "Gateway timeout",
                    "plainMessage": "External service timeout",
                    "action": "Try again later",
                    "uuid": "def-456",
                    "timestamp": "2024-01-01T00:00:00Z",
                    "severity": "MEDIUM",
                    "category": "TIMEOUT"
                  }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(504)
                .addHeader("Content-Type", "application/json")
                .setBody(errorBody));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductTimeoutServerException &&
                                ((ProductTimeoutServerException) throwable).getStatus().equals(HttpStatus.GATEWAY_TIMEOUT)
                )
                .verify();
    }

    @Test
    void whenGetProductReturns504_thenThrowsProductTimeoutException() {

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(504)
                .addHeader("Content-Type", "application/json")
                .setBody(""));

        StepVerifier.create(productHttpClientAdapter.getProductById("2"))
                .expectErrorMatches(throwable ->
                        throwable instanceof ProductServiceException &&
                                ((ProductServiceException) throwable).getStatus().equals(HttpStatus.GATEWAY_TIMEOUT)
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
                        throwable instanceof ShoppingProductTimeoutException &&
                                throwable.getMessage().contains("Estamos revisando el inventario")
                )
                .verify();
    }

    @Test
    void getProductById_shouldReturnErrorClientException() {
        String errorBody = """
                {
                  "data": "Timeout error",
                  "notifications": {
                    "code": "413",
                    "message": "Gateway timeout",
                    "plainMessage": "External service timeout",
                    "action": "Try again later",
                    "uuid": "def-456",
                    "timestamp": "2024-01-01T00:00:00Z",
                    "severity": "MEDIUM",
                    "category": "TIMEOUT"
                  }
                }
                """;

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(413)
                .setBody(errorBody)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(productHttpClientAdapter.getProductById("prod001"))
                .expectErrorMatches(ProductServiceException.class::isInstance)
                .verify();
    }
}
