package com.gage.shopping.service.domain.exception;

import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import lombok.Getter;

@Getter
public class CartNotFoundException extends RuntimeException{

    private final String code;

    public CartNotFoundException(CategoryErrorType code) {
        super(code.getMessage());
        this.code = code.getCode();

    }
}
