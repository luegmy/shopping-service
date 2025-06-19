package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;

import com.gage.shopping.service.domain.exception.CartItemNotEmptyException;
import com.gage.shopping.service.domain.exception.CartNotFoundException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductInternalServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductServiceException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductTimeoutServerException;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.Notification;
import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import com.gage.shopping.service.infrastructure.util.ErrorUtil;
import com.gage.shopping.service.infrastructure.util.GenericError;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class CartControllerAdvice {

    private final ErrorUtil errorUtil;

    @ExceptionHandler(CartItemNotEmptyException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public GenericError<Void, Notification> handleCartItemNotEmptyException(CartItemNotEmptyException ex) {
        return errorUtil.buildNotificationException(ex.getMessage(), CategoryErrorType.CART_ITEM_NOT_EMPTY, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CartNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GenericError<Void, Notification> handleCartNotFoundException(CartNotFoundException ex) {
        return errorUtil.buildNotificationException(ex.getMessage(), CategoryErrorType.CART_NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ProductServiceException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public GenericError<Void, Notification> handleProductServiceException(ProductServiceException ex) {
        return errorUtil.buildNotificationException(ex.getMessage(), CategoryErrorType.PRODUCT_GENERIC_ERROR, ex.getStatus());
    }

    @ExceptionHandler(ProductInternalServerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public GenericError<Void, Notification> handleProductInternalServerException(ProductInternalServerException ex) {
        return errorUtil.buildNotificationException(ex.getMessage(), CategoryErrorType.PRODUCT_INTERNAL_ERROR, ex.getStatus());
    }

    @ExceptionHandler(ProductTimeoutServerException.class)
    @ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
    public GenericError<Void, Notification> handleProductTimeoutServerException(ProductTimeoutServerException ex) {
        return errorUtil.buildNotificationException(ex.getMessage(), CategoryErrorType.PRODUCT_TIMEOUT_ERROR, ex.getStatus());
    }

}
