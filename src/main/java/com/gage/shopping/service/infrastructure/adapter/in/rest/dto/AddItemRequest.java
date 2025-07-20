package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

import com.gage.shopping.service.domain.exception.ShoppingErrorMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddItemRequest(
        @NotBlank(message = ShoppingErrorMessages.PRODUCT_ID_INVALID)
        String productId,
        @NotNull(message = ShoppingErrorMessages.QUANTITY_INVALID)
        @Min(value = 1, message = ShoppingErrorMessages.QUANTITY_INVALID)
        Integer quantity
) { }
