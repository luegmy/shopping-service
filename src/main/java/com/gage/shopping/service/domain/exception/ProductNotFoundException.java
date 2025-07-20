package com.gage.shopping.service.domain.exception;

import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import lombok.Getter;

@Getter
public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(CategoryErrorType code) {
        super(code.getMessage());
    }
}
