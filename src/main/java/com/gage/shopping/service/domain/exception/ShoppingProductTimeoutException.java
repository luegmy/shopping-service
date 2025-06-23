package com.gage.shopping.service.domain.exception;

import com.gage.shopping.service.infrastructure.util.ErrorEnum;
import lombok.Getter;

@Getter
public class ShoppingProductTimeoutException extends GenericException{

    private final ErrorEnum errorEnum;

    public ShoppingProductTimeoutException(ErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.errorEnum = errorEnum;
    }
}
