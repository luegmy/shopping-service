package com.gage.shopping.service.infrastructure.adapter.out.persistence.repository;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.mapper.CartRepositoryMapper;
import com.gage.shopping.service.infrastructure.util.CartEntityTestFactory;
import com.gage.shopping.service.infrastructure.util.CartTestFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartRepositoryAdapterTest {
    private static final Duration CART_TTL = Duration.ofHours(1);
    private static final String CART_KEY_PREFIX = "cart:";
    private static final String USER_ID = "user123";
    private static final String CART_KEY = CART_KEY_PREFIX + USER_ID;

    @Mock
    private ReactiveRedisTemplate<String, CartEntity> reactiveRedisTemplate;

    @Mock
    private ReactiveValueOperations<String, CartEntity> valueOps;

    @Mock
    private CartRepositoryMapper cartMapper;

    private CartRepositoryAdapter cartRepositoryAdapter;

    private Cart cart;
    private CartEntity cartEntity;


    @BeforeEach
    void setUp() {

        when(reactiveRedisTemplate.opsForValue()).thenReturn(valueOps);
        cartEntity = CartEntityTestFactory.createCartEntity();
        cart = CartTestFactory.createCart();
        cartRepositoryAdapter = new CartRepositoryAdapter(reactiveRedisTemplate, cartMapper);
    }

    @Test
    void saveCart_successfulSaveAndExpiration() {
        when(cartMapper.toEntity(cart)).thenReturn(cartEntity);
        when(valueOps.set(CART_KEY, cartEntity)).thenReturn(Mono.just(true));
        when(reactiveRedisTemplate.expire(CART_KEY, CART_TTL)).thenReturn(Mono.just(true));

        Mono<Boolean> result = cartRepositoryAdapter.saveCart(USER_ID, cart);

        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();

        verify(cartMapper).toEntity(cart);
        verify(valueOps).set(CART_KEY, cartEntity);
        verify(reactiveRedisTemplate).expire(CART_KEY, CART_TTL);
    }

    @Test
    void shouldGetCartSuccessfully() {
        when(valueOps.get(CART_KEY)).thenReturn(Mono.just(cartEntity));
        when(cartMapper.toModel(cartEntity)).thenReturn(cart);

        Mono<Cart> result = cartRepositoryAdapter.getCart(USER_ID);

        StepVerifier.create(result)
                .assertNext(cartVerify -> {
                    assertEquals(USER_ID, cartVerify.userId());
                    assertEquals(2, cartVerify.items().size());
                    assertEquals(BigDecimal.valueOf(60.0), cartVerify.total());
                })
                .verifyComplete();

        verify(valueOps).get(CART_KEY);
    }

    @Test
    void shouldDeleteCartSuccessfully() {

        when(reactiveRedisTemplate.delete(CART_KEY)).thenReturn(Mono.just(1L));

        Mono<Long> result = cartRepositoryAdapter.deleteCart(USER_ID);

        StepVerifier.create(result)
                .expectNext(1L)
                .verifyComplete();

        verify(reactiveRedisTemplate).delete(CART_KEY);
    }

}
