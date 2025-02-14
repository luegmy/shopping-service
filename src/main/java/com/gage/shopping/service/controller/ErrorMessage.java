package com.gage.shopping.service.controller;

import java.util.List;
import java.util.Map;

public record ErrorMessage(
        String code,
        List<Map<String, String >> messages
) {
}
