package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

import org.springframework.http.HttpStatus;

public class ProductInternalServerException extends ProductServiceException {

    public ProductInternalServerException(String message, HttpStatus status) {
        super(message, status);
    }
}
