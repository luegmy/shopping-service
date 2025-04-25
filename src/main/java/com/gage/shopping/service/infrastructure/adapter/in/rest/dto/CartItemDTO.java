package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

public record CartItemDTO (
        String id,
        String name,
        int quantity,
        double price
) {
}
