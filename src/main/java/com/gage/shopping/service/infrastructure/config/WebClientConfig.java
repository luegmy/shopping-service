package com.gage.shopping.service.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient productoWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl("https://fakestoreapi.com/products")
                .build();
    }
}
