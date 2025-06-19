package com.gage.shopping.service.infrastructure.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CategoryErrorType {
    CART_ITEM_NOT_EMPTY("BB001", "the cart cannot be empty.", "Add a product to the cart."),
    CART_NOT_FOUND("BB002", "No found carts", ""),
    PRODUCT_GENERIC_ERROR("SP001", "Product generic error.", Constants.ERROR_5XX),
    PRODUCT_INTERNAL_ERROR("SP002", "Product internal error.", Constants.ERROR_5XX),
    PRODUCT_TIMEOUT_ERROR("SP003", "Product timeout error.", Constants.ERROR_5XX);

    private final String code;
    private final String message;
    private final String action;

}

