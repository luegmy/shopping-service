package com.gage.shopping.service.domain.exception;

import com.gage.shopping.service.infrastructure.util.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ProductServiceUnavailableException extends RuntimeException{

    private final String code;
    private final HttpStatus status;

    public ProductServiceUnavailableException(ErrorCode code) {
        super(code.getMessage());
        this.code = code.getCode();
        this.status = code.getStatus();
    }
}
