package com.gage.shopping.service.domain.exception;

import java.util.List;

public class CartValidationException extends RuntimeException {
    private final List<String> errors;

    public CartValidationException(List<String> errors) {
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}

