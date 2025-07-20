package com.gage.shopping.service.infrastructure.adapter.out.http.exception;

import com.gage.shopping.service.infrastructure.adapter.out.http.dto.NotificationDto;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

@Getter
public class ProductGenericClientException extends RuntimeException implements Serializable {

    private final HttpStatus status;

    public ProductGenericClientException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}

