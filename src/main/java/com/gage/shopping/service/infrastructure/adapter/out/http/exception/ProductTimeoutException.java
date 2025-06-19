package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

import org.springframework.http.HttpStatus;

public class ProductTimeoutException extends ProductServiceException {

    public static final String DEFAULT_MESSAGE = "El servicio de productos tardó más del tiempo permitido en responder";

    public ProductTimeoutException() {
        this(DEFAULT_MESSAGE);
    }

    public ProductTimeoutException(String message) {
        super(message, HttpStatus.GATEWAY_TIMEOUT);
    }

}
