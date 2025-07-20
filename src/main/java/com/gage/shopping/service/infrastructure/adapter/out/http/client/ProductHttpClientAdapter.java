package com.gage.shopping.service.infrastructure.adapter.out.http.client;

import com.gage.shopping.service.application.port.out.ProductHttpClientPort;
import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.GenericError;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.NotificationDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.*;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import com.gage.shopping.service.infrastructure.util.ErrorMessageUtils;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.netty.handler.timeout.ReadTimeoutException;
import io.netty.handler.timeout.WriteTimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;


@Service
@RequiredArgsConstructor
@Slf4j
public class ProductHttpClientAdapter implements ProductHttpClientPort {

    private final WebClient productWebClient;
    private final CartClientMapper cartMapper;

    @Override
    @CircuitBreaker(name = "productService")
    @Retry(name = "productService")
    public Mono<Product> getProductById(String productId) {
        return productWebClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::buildErrorResponse)
                .bodyToMono(ProductDto.class)
                .map(cartMapper::toModel)
                .onErrorMap(throwable -> {

                    if (throwable instanceof ProductGenericServerException) {
                        log.warn("🌩️ Error inesperado al llamar API externa: {}", throwable.getMessage());
                        return throwable;
                    }

                    if (throwable instanceof ProductGenericClientException) {
                        log.warn("🌩️ Error esperado al llamar API externa: {}", throwable.getMessage());
                        return throwable;
                    }

                    if (isTimeoutException(throwable)) {
                        log.warn("⏱️ Timeout al conectar con product-service: {}", throwable.getMessage());
                        return new ProductTimeoutClientException(ErrorMessageUtils.PRODUCT_TIMEOUT_EXCEPTION);
                    }

                    if (isConnectException(throwable)) {
                        log.warn("❌ No se pudo establecer conexión con product-service: {}", throwable.getMessage());
                        return new ProductGenericServerException(ErrorMessageUtils.PRODUCT_CONNECTION_EXCEPTION);
                    }

                    return throwable;
                });
    }

    private Mono<? extends Throwable> buildErrorResponse(ClientResponse clientResponse) {
        HttpStatus status = HttpStatus.resolve(clientResponse.statusCode().value());
        if (status != null && status.is5xxServerError()) {
            return handleErrorServer(clientResponse, status);
        } else {
            return handleErrorClient(clientResponse,status);
        }
    }

    private Mono<? extends Throwable> handleErrorServer(ClientResponse clientResponse, HttpStatus status) {

        return clientResponse
                .bodyToMono(new ParameterizedTypeReference<GenericError<String, NotificationDto>>() {
                })
                .map(error -> {

                    NotificationDto notification = error.getNotification();

                    return buildException(status, notification.getPlainMessage());

                })
                .onErrorResume(ex -> {
                    log.warn("⚠️ No se pudo parsear el body para el status {}: {}", status, ex.toString());
                    return Mono.error(buildException(status, ErrorMessageUtils.PRODUCT_GENERIC_EXCEPTION));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ El body vino vacío para el status {}", status);
                    return Mono.error(buildException(status, ErrorMessageUtils.PRODUCT_GENERIC_EXCEPTION));
                }));
    }

    private Mono<? extends Throwable> handleErrorClient(ClientResponse clientResponse, HttpStatus status) {

        MediaType contentType = clientResponse.headers().contentType().orElse(MediaType.TEXT_PLAIN);

        if (!MediaType.APPLICATION_JSON.isCompatibleWith(contentType)) {
            log.warn("⚠️ Content-Type no soportado ({}) para parsear como GenericError", contentType);
            return Mono.error(new ProductGenericClientException(ErrorMessageUtils.PRODUCT_GENERIC_EXCEPTION, status));
        }
        return clientResponse
                .bodyToMono(new ParameterizedTypeReference<GenericError<String, NotificationDto>>() {
                })
                .flatMap(error ->
                        Mono.error(new ProductGenericClientException(error.getNotification().getPlainMessage(),status))
                );
    }

    private Throwable buildException(HttpStatus status, String message) {
        return switch (status) {
            case INTERNAL_SERVER_ERROR -> new ProductInternalServerException(message);
            case GATEWAY_TIMEOUT -> new ProductTimeoutServerException(message);
            default -> new ProductGenericServerException(message);
        };
    }

    private boolean isTimeoutException(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        log.error("⏳ Tiempo de espera agotado: {}", cause.getMessage());
        return cause instanceof SocketTimeoutException
                || cause instanceof ReadTimeoutException
                || cause instanceof WriteTimeoutException;
    }

    private boolean isConnectException(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        log.error("❌ No se pudo conectar: {}", cause.getMessage());
        return cause instanceof ConnectException
                || cause instanceof UnknownHostException;
    }

}


