package com.gage.shopping.service.infrastructure.adapter.out.http.client;

import com.gage.shopping.service.domain.exception.ShoppingProductTimeoutException;
import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.application.port.out.ProductHttpClientPort;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.NotificationDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductInternalServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductServiceException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductTimeoutServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.mapper.CartClientMapper;
import com.gage.shopping.service.infrastructure.util.ErrorEnum;
import com.gage.shopping.service.infrastructure.util.GenericError;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.netty.handler.timeout.ReadTimeoutException;
import io.netty.handler.timeout.WriteTimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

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
                .uri("/{id}", productId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this::buildErrorResponse)
                .bodyToMono(ProductDto.class)
                .map(cartMapper::toModel)
                .onErrorMap(this::handleConnectionErrors);
    }

    private Mono<? extends Throwable> buildErrorResponse(ClientResponse clientResponse) {
        HttpStatus status = HttpStatus.resolve(clientResponse.statusCode().value());
        if (status != null && status.is5xxServerError()) {
            return handleErrorServer(clientResponse);
        } else {
            return handleErrorClient(clientResponse);
        }
    }

    private Throwable handleConnectionErrors(Throwable throwable) {
        if (isTimeoutException(throwable)) {
            return new ShoppingProductTimeoutException(ErrorEnum.PRODUCT_TIMEOUT_ERROR);
        }
        return throwable;
    }

    private boolean isTimeoutException(Throwable throwable) {
        return throwable instanceof SocketTimeoutException
                || throwable instanceof ReadTimeoutException
                || throwable instanceof WriteTimeoutException
                || throwable instanceof ConnectException
                || (throwable.getCause() != null && isTimeoutException(throwable.getCause()));
    }


    private Mono<? extends Throwable> handleErrorServer(ClientResponse clientResponse) {

        HttpStatus status = HttpStatus.resolve(clientResponse.statusCode().value());

        return clientResponse
                .bodyToMono(new ParameterizedTypeReference<GenericError<String, NotificationDto>>() {
                })
                .flatMap(error -> {
                    NotificationDto notification = error.getNotifications();

                    Throwable exception = switch (status) {
                        case INTERNAL_SERVER_ERROR ->
                                new ProductInternalServerException(notification.getPlainMessage(), status);
                        case GATEWAY_TIMEOUT ->
                                new ProductTimeoutServerException(notification.getPlainMessage(), status);
                        default ->
                                new ProductServiceException(notification.getPlainMessage(), INTERNAL_SERVER_ERROR);
                    };
                    return Mono.<Throwable>error(exception);
                })
                .switchIfEmpty(Mono.defer(() ->
                        Mono.<Throwable>error(new ProductServiceException("", status))
                ));
    }

    private Mono<? extends Throwable> handleErrorClient(ClientResponse clientResponse) {

        return clientResponse
                .bodyToMono(new ParameterizedTypeReference<GenericError<String, NotificationDto>>() {
                })
                .flatMap(error ->
                        Mono.just(new ProductServiceException(error.getData(),
                                HttpStatus.resolve(clientResponse.statusCode().value()),
                                error.getNotifications()))
                );
    }
}


