package com.gage.shopping.service.infrastructure.adapter.out.persistence.entity;

import java.math.BigDecimal;

public record CartItemEntity(
        String productId,
        String productName,
        int quantity,
        BigDecimal price) {

}
