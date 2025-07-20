package com.gage.shopping.service.infrastructure.adapter.out.http;

import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.infrastructure.adapter.out.http.client.ProductHttpClientAdapter;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductHttpClientAdapterTest {

    @Mock
    private WebClient productWebClient;

    @Mock
    private WebClient.RequestHeadersUriSpec headersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec headersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private CartClientMapper cartMapper;

    @InjectMocks
    private ProductHttpClientAdapter productHttpClientAdapter;

    @Test
    void shouldGetProductByIdSuccessfully() {
        String productId = "123";
        ProductDto productDto = new ProductDto("123", "Test Product", BigDecimal.valueOf(25.00));
        Product product = new Product("123", "Test Product", BigDecimal.valueOf(25.00));

        when(productWebClient.get()).thenReturn(headersUriSpec);
        when(headersUriSpec.uri("/products/{id}", productId)).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ProductDto.class)).thenReturn(Mono.just(productDto));
        when(cartMapper.toModel(productDto)).thenReturn(product);

        Mono<Product> result = productHttpClientAdapter.getProductById(productId);

        StepVerifier.create(result)
                .expectNext(product)
                .verifyComplete();
    }
}

