package com.example.shipping.consumer;

import com.example.common.dto.OrderEvent;
import com.example.shipping.producer.ShippingProducer;
import com.example.shipping.service.ShippingProcessor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class PayedOrderListener {

    private final ShippingProcessor processor;
    private final ShippingProducer producer;

    public PayedOrderListener(ShippingProcessor processor, ShippingProducer producer) {
        this.processor = processor;
        this.producer = producer;
    }

    @KafkaListener(
            topics = "#{ '${app.kafka.topics.payed}' }",
            containerFactory = "kafkaListenerFactory"
    )
    public void onPayed(@Payload OrderEvent order) {
        String tracking = processor.ship(order);
        producer.publish(order.getOrderId(), tracking);
    }
}
