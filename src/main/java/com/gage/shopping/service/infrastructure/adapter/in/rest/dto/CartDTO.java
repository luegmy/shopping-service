package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

import com.gage.shopping.service.domain.model.CartItem;

import java.util.List;

public record CartDTO (
        String userId,
        List<CartItem> items,
        double total
) {
}
