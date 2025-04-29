package com.gage.shopping.service.infrastructure.adapter.out.http.mapper;

import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CartClientMapper {

    Product toModel(ProductDto productDto);
}
