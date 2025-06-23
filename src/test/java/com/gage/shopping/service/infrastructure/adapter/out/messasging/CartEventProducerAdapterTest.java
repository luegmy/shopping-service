package com.gage.shopping.service.infrastructure.adapter.out.messasging;

import com.gage.shared.library.dto.CartEventDTO;
import com.gage.shopping.service.ShoppingAbstractTest;
import com.gage.shopping.service.domain.evet.CartCheckoutEvent;
import com.gage.shopping.service.infrastructure.adapter.out.messasging.mapper.CartProducerMapper;
import com.gage.shopping.service.infrastructure.adapter.out.messasging.producer.CartEventProducerAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartEventProducerAdapterTest extends ShoppingAbstractTest {

    @Mock
    private ReactiveKafkaProducerTemplate<String, CartEventDTO> template;
    @Mock
    private CartProducerMapper cartProducerMapper;
    @InjectMocks
    private CartEventProducerAdapter cartEventProducerAdapter;

    private CartEventDTO cartEventDTO;
    private CartCheckoutEvent cartCheckoutEvent;

    @BeforeEach
    void setUp() throws Exception {
        cartEventDTO = convertToObject("CartEvent.json", CartEventDTO.class);
        cartCheckoutEvent = convertToObject("CartEvent.json", CartCheckoutEvent.class);
    }

    @Test
    void shouldPublisherCheckoutCart() {

        when(cartProducerMapper.toEventDto(any(CartCheckoutEvent.class))).thenReturn(cartEventDTO);
        when(template.send(anyString(), any(CartEventDTO.class))).thenReturn(Mono.empty());

        StepVerifier.create(cartEventProducerAdapter.publisherCheckoutCart(cartCheckoutEvent))
                .verifyComplete();

        verify(cartProducerMapper,times(1)).toEventDto(any(CartCheckoutEvent.class));
        verify(template,times(1)).send(anyString(), any(CartEventDTO.class));

    }
}
