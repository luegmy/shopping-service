package com.gage.shopping.service.domain.model;

import java.math.BigDecimal;

public record CartItem(
        String productId,
        String productName,
        int quantity,
        BigDecimal price)
{

}
