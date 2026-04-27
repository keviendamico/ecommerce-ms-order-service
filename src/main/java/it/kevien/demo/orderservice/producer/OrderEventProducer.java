package it.kevien.demo.orderservice.producer;

import it.kevien.demo.orderservice.configuration.OrderConfigurationProperties;
import it.kevien.demo.sharedevents.model.order.OrderCreated;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventProducer {

    private final OrderConfigurationProperties properties;
    private final KafkaTemplate<String, OrderCreated> kafkaTemplate;

    public OrderEventProducer(OrderConfigurationProperties properties, KafkaTemplate<String, OrderCreated> kafkaTemplate) {
        this.properties = properties;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(OrderCreated event) {
        String orderId = event.getOrderId().toString();
        kafkaTemplate.send(properties.orderCreatedTopic(), orderId, event).whenComplete((result, ex) -> {
            if (ex != null) log.error("[ORDER] Failed to publish OrderCreated - orderId={}", orderId, ex);
            else log.info("[ORDER] OrderCreated published - orderId={}, customerId={}, total={}", orderId, event.getCustomerId().toString(), event.getTotalAmount());
        });
    }
}
