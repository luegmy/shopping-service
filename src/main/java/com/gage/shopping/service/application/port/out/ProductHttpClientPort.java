package com.gage.shopping.service.application.port.out;

import com.gage.shopping.service.domain.model.Product;
import reactor.core.publisher.Mono;

public interface ProductHttpClientPort {

    Mono<Product> getProductById(String productId);
}
