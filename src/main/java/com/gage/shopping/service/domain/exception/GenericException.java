package com.gage.shopping.service.domain.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GenericException extends RuntimeException {

    private final String key;
    private final Object[] args;


    public GenericException(String message) {
        super(message);
        this.key = message;
        this.args = null;
    }

    public GenericException(final String key, Object[] args) {
        super(key);
        this.key = key;
        this.args = args;
    }
}
