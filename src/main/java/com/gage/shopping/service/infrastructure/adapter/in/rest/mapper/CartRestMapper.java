package com.gage.shopping.service.infrastructure.adapter.in.rest.mapper;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.model.CartItem;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartDTO;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.CartItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface CartRestMapper {

    CartDTO toCartDto(Cart cart);

    @Mapping(target = "id", source = "productId")
    @Mapping(target = "name", source = "productName")
    CartItemDTO toCartItemDto(CartItem cartItem);

    Cart toCart(CartDTO cartDTO);

    @Mapping(source = "id", target = "productId")
    @Mapping(source = "name", target = "productName")
    CartItem toCartItem(CartItemDTO cartItemDTO);
}
