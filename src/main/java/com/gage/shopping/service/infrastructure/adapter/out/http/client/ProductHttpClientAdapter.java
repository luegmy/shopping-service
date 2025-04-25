package com.gage.shopping.service.infrastructure.adapter.out.http.client;

import com.gage.shopping.service.domain.mapper.CartMapper;
import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.domain.port.out.ProductHttpClientPort;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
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
    private final CartMapper cartMapper;

    @Override
    public Mono<Product> getProductById(String productId) {
        return productWebClient.get()
                .uri("/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .map(cartMapper::toModel)
                .onErrorResume(e -> {
                    // Log del error
                    log.error("Error al obtener el producto con ID: {} - {}", productId, e.getMessage());
                    return Mono.empty(); // O podrías devolver un Mono con un ProductoResponse vacío o un error específico
                });

    }
}
