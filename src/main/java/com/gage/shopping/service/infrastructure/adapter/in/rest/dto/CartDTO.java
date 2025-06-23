package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;


import java.math.BigDecimal;
import java.util.List;

public record CartDTO (
        String cartId,
        String userId,
        List<CartItemDTO> items,
        BigDecimal total
) {
}
