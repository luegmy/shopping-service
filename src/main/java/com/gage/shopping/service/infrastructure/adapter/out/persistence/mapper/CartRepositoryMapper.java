package com.gage.shopping.service.infrastructure.adapter.out.persistence.mapper;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CartRepositoryMapper {

    CartEntity toEntity(Cart cart);
    Cart toModel(CartEntity cartEntity);

}
