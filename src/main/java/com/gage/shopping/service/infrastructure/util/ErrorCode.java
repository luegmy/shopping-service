package com.gage.shopping.service.infrastructure.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    CART_NOT_FOUND("BD001", "No found carts");

    private final String code;
    private final String message;

}

