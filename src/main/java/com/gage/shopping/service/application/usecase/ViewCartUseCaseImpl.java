package com.gage.shopping.service.application.usecase;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.application.port.in.ViewCartUseCase;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ViewCartUseCaseImpl implements ViewCartUseCase {

    private final CartRepositoryPort cartRepositoryPort;

    @Override
    public Mono<Cart> getCart(String userId) {
        return cartRepositoryPort.getCart(userId)
                .defaultIfEmpty(new Cart(userId));

    }
}
