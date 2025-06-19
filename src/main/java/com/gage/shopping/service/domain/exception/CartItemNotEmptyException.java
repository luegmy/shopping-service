package com.gage.shopping.service.domain.exception;

import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import lombok.Getter;

@Getter
public class CartItemNotEmptyException extends RuntimeException{

    private final String code;

    public CartItemNotEmptyException(CategoryErrorType code) {
        super(code.getMessage());
        this.code = code.getCode();

    }
}
