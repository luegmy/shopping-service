package com.gage.shopping.service.domain.model;

public record CartItem(
        String productId,
        String productName,
        int quantity,
        double price)
{

}
