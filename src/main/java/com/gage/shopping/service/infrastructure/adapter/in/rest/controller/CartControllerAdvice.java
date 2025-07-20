package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;

import com.gage.shopping.service.domain.exception.CartItemNotEmptyException;
import com.gage.shopping.service.domain.exception.CartNotFoundException;
import com.gage.shopping.service.domain.exception.ProductNotFoundException;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.Notification;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductGenericClientException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductInternalServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductGenericServerException;
import com.gage.shopping.service.infrastructure.adapter.out.http.exception.ProductTimeoutServerException;
import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.GenericError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class CartControllerAdvice {

    private final MessageSource messageSource;

    private String getMessages(Throwable ex) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(ex.getMessage(), null, locale);
    }

    public List<String> getMessages(List<FieldError> keys) {
        Locale locale = LocaleContextHolder.getLocale();
        return keys.stream()
                .map(key -> messageSource.getMessage(Objects.requireNonNull(key.getDefaultMessage()), null, locale))
                .toList();
    }

    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public GenericError<Void, Notification> handleWebExchangeBindException(WebExchangeBindException ex) {
        log.error("handleWebExchangeBindException", ex);
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex.getFieldErrors()), CategoryErrorType.CART_DATA_INVALID);
    }

    @ExceptionHandler(CartItemNotEmptyException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public GenericError<Void, Notification> handleCartItemNotEmptyException(CartItemNotEmptyException ex) {
        log.error("handleCartItemNotEmptyException", ex);
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.CART_ITEM_NOT_EMPTY, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GenericError<Void, Notification> handleProductNotFoundException(ProductNotFoundException ex) {
        log.error("handleProductNotFoundException", ex);
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.CART_PRODUCT_NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CartNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public GenericError<Void, Notification> handleCartNotFoundException(CartNotFoundException ex) {
        log.error("handleCartNotFoundException", ex);
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.CART_NOT_FOUND, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ProductGenericServerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public GenericError<Void, Notification> handleProductServiceException(ProductGenericServerException ex) {
        log.error("handleProductServiceException: {}", ex.getMessage());
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.PRODUCT_GENERIC_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ProductInternalServerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public GenericError<Void, Notification> handleProductInternalServerException(ProductInternalServerException ex) {
        log.error("handleProductInternalServerException: {}", ex.getMessage());
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.PRODUCT_INTERNAL_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ProductTimeoutServerException.class)
    @ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
    public GenericError<Void, Notification> handleProductTimeoutServerException(ProductTimeoutServerException ex) {
        log.error("handleProductTimeoutServerException: {}", ex.getMessage());
        return CartControllerAdviceUtil.buildNotificationException(getMessages(ex), CategoryErrorType.PRODUCT_TIMEOUT_ERROR, HttpStatus.GATEWAY_TIMEOUT);
    }

    @ExceptionHandler(ProductGenericClientException.class)
    public ResponseEntity<GenericError<Void, Notification>>handleProductGenericClientException(ProductGenericClientException ex) {
        log.error("handleProductGenericClientException", ex);

        HttpStatus status = ex.getStatus();

        GenericError<Void, Notification> body = CartControllerAdviceUtil.buildNotificationException(
                getMessages(ex),
                CategoryErrorType.CART_PRODUCT_NOT_FOUND,
                status
        );

        return ResponseEntity.status(status).body(body);
    }

}
