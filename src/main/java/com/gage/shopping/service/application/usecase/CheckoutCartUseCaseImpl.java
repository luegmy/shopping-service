package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.domain.evet.CartCheckoutEvent;
import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.domain.port.in.CheckoutCartUseCase;
import com.gage.shopping.service.domain.port.out.CartEventProducerPort;
import com.gage.shopping.service.domain.port.out.CartRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutCartUseCaseImpl implements CheckoutCartUseCase {

    private final CartRepositoryPort cartRepositoryPort;
    private final CartEventProducerPort cartEventProducerPort;

    @Override
    public Mono<Void> checkoutCart(String userId, Cart cart) {
        return validateCart(cart)
                .flatMap(validatedCart -> cartRepositoryPort.saveCart(userId, validatedCart)
                        .doOnError(e -> log.error("Error al guardar el carrito para el usuario {}", userId, e))
                        .thenReturn(validatedCart))
                .flatMap(validatedCart -> cartEventProducerPort.publisherCheckoutCart(mapToEvent(userId, validatedCart))
                        .doOnError(e -> log.error("Error al publicar el evento de checkout para el usuario {}", userId, e)))
                .onErrorResume(IllegalStateException.class, e -> {
                    log.warn("El carrito del usuario {} está vacío.", userId);
                    return Mono.error(e);
                })
                .onErrorResume(Throwable.class, e -> {
                    log.error("Error general durante el checkout del carrito del usuario {}", userId, e);
                    return Mono.error(new RuntimeException("Error al procesar el checkout del carrito."));
                });

    }

    private Mono<Cart> validateCart(Cart cart) {
        return Mono.justOrEmpty(cart)
                .filter(c -> !c.items().isEmpty())
                .switchIfEmpty(Mono.error(new IllegalStateException("El carrito está vacío o no existe.")));
    }

    private CartCheckoutEvent mapToEvent(String userId, Cart cart) {
        List<CartCheckoutEvent.CartItemEvent> itemEvents = cart.items().stream()
                .map(item -> new CartCheckoutEvent.CartItemEvent(
                        item.productId(),
                        item.quantity(),
                        item.price()
                ))
                .toList();

        return new CartCheckoutEvent(cart.cartId(), userId, itemEvents, Instant.now(), cart.total());

    }
}
