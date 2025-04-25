package com.gage.shopping.service.infrastructure.adapter.out.http.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProductDto(
        String id,
        @JsonProperty("title") String name,
        double price
) {
}
