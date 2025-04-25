package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;

import java.util.List;
import java.util.Map;

public record ErrorMessage(
        String code,
        List<Map<String, String >> messages
) {
}
