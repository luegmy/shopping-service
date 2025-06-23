package com.gage.shopping.service.infrastructure.adapter.out.messasging.mapper;

import com.gage.shared.library.dto.CartEventDTO;
import com.gage.shopping.service.domain.evet.CartCheckoutEvent;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CartProducerMapper {

    CartEventDTO toEventDto(CartCheckoutEvent cartCheckoutEvent);

}
