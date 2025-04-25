package com.gage.shopping.service.infrastructure.config;

import com.gage.shopping.service.domain.model.Cart;
import com.gage.shopping.service.infrastructure.adapter.out.persistence.entity.CartEntity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, CartEntity> reactiveCartRedisTemplate(ReactiveRedisConnectionFactory factory) {
        Jackson2JsonRedisSerializer<CartEntity> jsonSerializer = new Jackson2JsonRedisSerializer<>(CartEntity.class);
        RedisSerializationContext<String, CartEntity> context = RedisSerializationContext
                .<String, CartEntity>newSerializationContext(jsonSerializer)
                .key(StringRedisSerializer.UTF_8) // Serializador para las claves (String en este caso)
                .value(jsonSerializer) // Serializador para los valores (tu objeto Cart)
                .hashKey(StringRedisSerializer.UTF_8) // Serializador para las claves hash (String)
                .hashValue(jsonSerializer) // Serializador para los valores hash (tu objeto Cart)
                .build();
        return new ReactiveRedisTemplate<>(factory, context);
    }

}
