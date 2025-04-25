package com.gage.shopping.service.infrastructure.adapter.out.messasing;

import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private static final String TOPIC = "order.created";

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
        kafkaTemplate.send(TOPIC, event);
        log.info("ORDER_CREATED enviado para ID: {}", event.getOrderId());
    }
}
