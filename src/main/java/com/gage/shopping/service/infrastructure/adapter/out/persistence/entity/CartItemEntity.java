package com.gage.shopping.service.infrastructure.adapter.out.persistence.entity;

public record CartItemEntity(
        String productId,
        String productName,
        int quantity,
        double price) {

}
