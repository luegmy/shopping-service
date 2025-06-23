package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

import com.gage.shopping.service.infrastructure.adapter.out.http.dto.NotificationDto;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

@Getter
public class ProductServiceException extends RuntimeException implements Serializable {

    private final HttpStatus status;
    private final transient NotificationDto notification;

    public ProductServiceException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.notification = null;
    }

    public ProductServiceException(String message, HttpStatus status, NotificationDto notification) {
        super(message);
        this.status = status;
        this.notification = new NotificationDto(notification);
    }
}
