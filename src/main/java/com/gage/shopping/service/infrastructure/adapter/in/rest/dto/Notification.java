package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;

import java.util.Map;


@Builder
public record Notification(

        String category,
        String code,
        String message,
        String description,
        String action,
        @JsonIgnore
        Map<String, String> metadata,
        String uuid,
        String timestamp,
        String severity
) {
}

