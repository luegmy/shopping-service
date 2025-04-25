package com.gage.shopping.service.domain.port.out;

import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.OrderCreatedEvent;
import reactor.core.publisher.Mono;

public interface OrderEventProducerPort {
    Mono<Void> sendOrderCreatedEvent(OrderCreatedEvent orderCreatedEvent);

}
