package com.gage.shopping.service.infrastructure.adapter.out.persistence.entity;

import com.gage.shopping.service.domain.model.CartItem;

import java.util.List;


public record CartEntity(
        String userId,
        List<CartItem> items,
        double total
) {
}
