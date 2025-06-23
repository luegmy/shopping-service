package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

import org.springframework.http.HttpStatus;

public class ProductTimeoutServerException extends ProductServiceException {

    public ProductTimeoutServerException(String message, HttpStatus status) {
        super(message, status);
    }
}
