package com.gage.shopping.service.domain.evet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CartCheckoutEvent(

        String cartId,
        String userId,
        List<CartItemEvent> items,
        Instant checkoutAt,
        BigDecimal total
) {
    public record CartItemEvent(String productId, int quantity, BigDecimal price) {}
}
