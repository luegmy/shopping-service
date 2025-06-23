package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;

public record CartItemDTO (
        String id,
        String name,
        int quantity,
        BigDecimal price
) {
}
