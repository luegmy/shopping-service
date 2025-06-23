package com.gage.shopping.service.infrastructure.adapter.out.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ProductDto(
        String id,
        @JsonProperty("title") String name,
        BigDecimal price
) {
}
