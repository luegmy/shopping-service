package com.gage.shopping.service.infrastructure.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    CART_NOT_FOUND("BD001", "No found carts",HttpStatus.NOT_FOUND),
    PRODUCT_SERVICE_UNAVAILABLE("SP001","\n" +
            "Product service temporarily unavailable. Please try again later.",HttpStatus.SERVICE_UNAVAILABLE);

    private final String code;
    private final String message;
    private final HttpStatus status;

}

