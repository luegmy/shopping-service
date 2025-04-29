package com.gage.shopping.service.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

        if (newItem.quantity() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        if (newItem.productId() == null || newItem.productId().isBlank()) {
            throw new IllegalArgumentException("El ID del producto no puede estar vacío.");
        }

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
                .map(item -> item.productId().equals(productId) ?
                        new CartItem(item.productId(), item.productName(), quantity, item.price()) : item)
                .toList();
        return new Cart(cartId, userId, newItems, calculateTotal(newItems));
    }

    private List<CartItem> getCartItems(CartItem newItem) {
        List<CartItem> updatedItems = new ArrayList<>(items());
        boolean found = false;

        for (int i = 0; i < updatedItems.size(); i++) {
            CartItem existingItem = updatedItems.get(i);
            if (existingItem.productId().equals(newItem.productId())) {
                updatedItems.set(i, new CartItem(existingItem.productId(), existingItem.productName(),
                        existingItem.quantity() + newItem.quantity(), existingItem.price()));
                found = true;
                break;
            }
        }

        if (!found) {
            updatedItems.add(newItem);
        }
        return updatedItems;
    }

    private BigDecimal calculateTotal(List<CartItem> items) {
        return items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
