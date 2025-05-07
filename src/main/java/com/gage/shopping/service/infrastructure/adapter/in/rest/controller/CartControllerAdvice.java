package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;

import com.gage.shopping.service.domain.exception.ProductServiceUnavailableException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CartControllerAdvice {

    @ExceptionHandler(ProductServiceUnavailableException.class)
    public ResponseEntity<Object> handleProductUnavailableException(ProductServiceUnavailableException ex) {
        return new ResponseEntity<>(ex.getMessage(), ex.getStatus());
    }
}
