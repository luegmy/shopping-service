package com.gage.shopping.service.infrastructure.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CategoryErrorType {
    CART_DATA_INVALID("SS001", "Data invalid", "Enter data valid."),
    CART_ITEM_NOT_EMPTY("SS002", "error.cart.item.no.empty", ""),
    CART_NOT_FOUND("SS003", "error.cart.no.found", ""),
    CART_PRODUCT_NOT_FOUND("SS004", "error.product.no.found", ""),

    PRODUCT_GENERIC_ERROR("SP001", "Product generic error.", Constants.ERROR_5XX),
    PRODUCT_INTERNAL_ERROR("SP002", "Product internal error.", Constants.ERROR_5XX),
    PRODUCT_TIMEOUT_ERROR("SP003", "Product timeout error.", Constants.ERROR_5XX);

    private final String code;
    private final String message;
    private final String action;

}

