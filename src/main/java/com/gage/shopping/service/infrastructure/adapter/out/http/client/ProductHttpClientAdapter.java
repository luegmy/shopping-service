package com.gage.shopping.service.infrastructure.adapter.out.http.client;

import com.gage.shopping.service.domain.exception.ProductServiceUnavailableException;
import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.domain.port.out.ProductHttpClientPort;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import com.gage.shopping.service.infrastructure.util.ErrorCode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductHttpClientAdapter implements ProductHttpClientPort {

    private final WebClient productWebClient;
    private final CartClientMapper cartMapper;

    @Override
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackGetProduct")
    @Retry(name = "productService")
    public Mono<Product> getProductById(String productId) {
        return productWebClient.get()
                .uri("/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .map(cartMapper::toModel);
    }

    private Mono<Product> fallbackGetProduct(String id, Throwable ex) {
        return Mono.error(new ProductServiceUnavailableException(ErrorCode.PRODUCT_SERVICE_UNAVAILABLE));
    }

}
