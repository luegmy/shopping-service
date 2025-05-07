package com.gage.shopping.service.infrastructure.util;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

public class CartTestFactory {

    private CartTestFactory() {
    }

    public static Cart createCart() {
        List<CartItem> items = List.of(
                new CartItem("p001", "product-1", 2, BigDecimal.valueOf(24.0)),
                new CartItem("p002", "product-2", 1, BigDecimal.valueOf(12.0))
        );
        return createCartWithItems("cart123","user123", items);
    }

    public static Cart createCartWithItems(String cartId, String userId, List<CartItem> items) {
        BigDecimal totalPrice = calculateTotalPrice(items);
        return new Cart(cartId, userId, items, totalPrice);
    }

    private static BigDecimal calculateTotalPrice(List<CartItem> items) {
        return items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }
}

