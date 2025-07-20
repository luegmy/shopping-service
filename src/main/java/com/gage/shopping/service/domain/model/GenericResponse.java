package com.gage.shopping.service.domain.model;

import lombok.*;

import java.util.List;

@Builder
public record GenericResponse<T, N>(
        T data,
        List<N> notifications
) {
}
