package com.gage.shopping.service.domain.mapper;

import com.gage.shopping.service.domain.model.Product;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.out.http.dto.ProductDto;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CartMapper {

    CartDTO toDto(Cart cart);
    CartEntity toEntity(Cart cart);

    Cart toModel(CartEntity cartEntity);
    Cart toModel(CartDTO cartDTO);

    Product toModel(ProductDto productDto);

}
