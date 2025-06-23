package com.gage.shopping.service.infrastructure.util;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorEnum {

    PRODUCT_TIMEOUT_ERROR("504", "Estamos revisando el inventario",
            "Podras verificar la consulta dentro de unos minutos");

    private final String code;
    private final String message;
    private final String description;
}
