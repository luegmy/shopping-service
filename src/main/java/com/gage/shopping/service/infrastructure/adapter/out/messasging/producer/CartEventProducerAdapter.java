package com.gage.shopping.service.infrastructure.adapter.out.messasging.producer;


import com.gage.shared.library.dto.CartEventDTO;
import com.gage.shopping.service.domain.evet.CartCheckoutEvent;
import com.gage.shopping.service.domain.port.out.CartEventProducerPort;
import com.gage.shopping.service.infrastructure.adapter.out.messasging.mapper.CartProducerMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@AllArgsConstructor
public class CartEventProducerAdapter implements CartEventProducerPort {

    private final ReactiveKafkaProducerTemplate<String, CartEventDTO> kafkaTemplate;
    private final CartProducerMapper cartMapper;
    private static final String TOPIC = "cart-checkout";


    @Override
    public Mono<Void> publisherCheckoutCart(CartCheckoutEvent checkoutEvent) {
        CartEventDTO event=cartMapper.toEventDto(checkoutEvent);
        return Mono.fromRunnable(() -> kafkaTemplate.send(TOPIC, event))
                .doOnTerminate(() -> log.info("Evento publicado: {}", event.toString()))
                .then();
    }
}
