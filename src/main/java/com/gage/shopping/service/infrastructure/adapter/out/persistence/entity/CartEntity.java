package com.gage.shopping.service.infrastructure.adapter.out.persistence.entity;


import java.math.BigDecimal;
import java.util.List;


public record CartEntity(
        String cartId,
        String userId,
        List<CartItemEntity> items,
        BigDecimal total
) {
}
