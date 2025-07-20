package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

public class ProductTimeoutClientException extends RuntimeException {
    public ProductTimeoutClientException(String message) {
        super(message);
    }
}
