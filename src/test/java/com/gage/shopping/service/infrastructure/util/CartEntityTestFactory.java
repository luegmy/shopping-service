package com.gage.shopping.service.infrastructure.util;

import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartItemEntity;

import java.math.BigDecimal;
import java.util.List;

public class CartEntityTestFactory {

    private CartEntityTestFactory() {
    }

    public static CartEntity createCartEntity() {
        List<CartItemEntity> items = List.of(
                new CartItemEntity("p001", "product-1", 2, BigDecimal.valueOf(24.0)),
                new CartItemEntity("p002", "product-2", 1, BigDecimal.valueOf(12.0))
        );
        return createCartEntityWithItems("cart123","user123", items);
    }

    public static CartEntity createCartEntityWithItems(String cartId, String userId, List<CartItemEntity> items) {
        BigDecimal totalPrice = calculateTotalPrice(items);
        return new CartEntity(cartId, userId, items, totalPrice);
    }

    private static BigDecimal calculateTotalPrice(List<CartItemEntity> items) {
        return items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }
}



