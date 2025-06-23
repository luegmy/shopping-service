package com.gage.shopping.service.domain.model;

import java.math.BigDecimal;

public record Product(
        String id,
        String name,
        BigDecimal price
) {
}
