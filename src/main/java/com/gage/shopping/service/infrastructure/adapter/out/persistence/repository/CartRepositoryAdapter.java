package com.gage.shopping.service.infrastructure.adapter.out.persistence.repository;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.application.port.out.CartRepositoryPort;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.mapper.CartRepositoryMapper;
import io.lettuce.core.RedisConnectionException;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Repository
public class CartRepositoryAdapter implements CartRepositoryPort {

    private static final Duration CART_TTL = Duration.ofHours(1);
    private static final String CART_KEY_PREFIX = "cart:";

    private final ReactiveValueOperations<String, CartEntity> valueOps;
    private final ReactiveRedisTemplate<String, CartEntity> reactiveRedisTemplate;
    private final CartRepositoryMapper cartMapper;

    public CartRepositoryAdapter(ReactiveRedisTemplate<String, CartEntity> reactiveRedisTemplate,
                                 CartRepositoryMapper cartMapper) {
        this.valueOps = reactiveRedisTemplate.opsForValue();
        this.cartMapper = cartMapper;
        this.reactiveRedisTemplate = reactiveRedisTemplate;
    }

    @Override
    public Mono<Boolean> saveCart(String userId, Cart cart) {
        String key = getCartKey(userId);
        return valueOps.set(key, cartMapper.toEntity(cart))
                .flatMap(success -> reactiveRedisTemplate.expire(key, CART_TTL).thenReturn(success))
                .onErrorResume(ex -> Mono.error(new RedisConnectionException(ex.getMessage())));
    }

    @Override
    public Mono<Cart> getCart(String userId) {
        return valueOps.get(getCartKey(userId)).map(cartMapper::toModel);

    }

    @Override
    public Mono<Long> deleteCart(String userId) {
        return reactiveRedisTemplate.delete(getCartKey(userId));

    }

    private String getCartKey(String userId) {
        return CART_KEY_PREFIX + userId;
    }
}
