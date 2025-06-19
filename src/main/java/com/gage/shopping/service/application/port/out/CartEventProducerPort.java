package com.gage.shopping.service.application.port.out;

import com.gage.shopping.service.domain.evet.CartCheckoutEvent;
import reactor.core.publisher.Mono;

public interface CartEventProducerPort {
    Mono<Void> publisherCheckoutCart(CartCheckoutEvent checkoutEvent);

}
