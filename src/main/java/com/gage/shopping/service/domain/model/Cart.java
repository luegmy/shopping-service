package com.gage.shopping.service.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record Cart(
        String cartId,
        String userId,
        List<CartItem> items,
        BigDecimal total
) {

    public Cart(String userId) {
        this(UUID.randomUUID().toString(), userId, new ArrayList<>(), BigDecimal.ZERO);
    }

    public Cart addItem(CartItem newItem) {

        validate(newItem);

        List<CartItem> updatedItems = getCartItems(newItem);
        return new Cart(cartId, userId, updatedItems, calculateTotal(updatedItems));
    }

    public Cart deleteItem(String productId) {
        List<CartItem> newItems = items().stream()
                .filter(item -> !item.productId().equals(productId))
                .toList();
        return new Cart(cartId, userId, newItems, calculateTotal(newItems));
    }


    public Cart updateQuantity(String productId, int quantity) {
        List<CartItem> newItems = items().stream()
                .map(item -> item.productId().equals(productId)
                        ? new CartItem(item.productId(), item.productName(), quantity, item.price())
                        : item)
                .toList();
        return new Cart(cartId, userId, newItems, calculateTotal(newItems));
    }

    private void validate(CartItem item) {
        check(item.quantity() > 0, "La cantidad debe ser mayor a 0");
        check(item.productId() != null && !item.productId().isBlank(), "El ID del producto no puede estar vacío.");
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }

    private List<CartItem> getCartItems(CartItem newItem) {

        boolean exists = items().stream()
                .anyMatch(item -> item.productId().equals(newItem.productId()));

        List<CartItem> updatedItems = items().stream()
                .map(item -> item.productId().equals(newItem.productId())
                                ? new CartItem(item.productId(), item.productName(), item.quantity() + newItem.quantity(), item.price())
                                : item
                )
                .collect(Collectors.toCollection(ArrayList::new));

        if (!exists) {
            updatedItems.add(newItem);
        }

        return List.copyOf(updatedItems);
    }

    private BigDecimal calculateTotal(List<CartItem> items) {
        return items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
