package com.example.shipping.producer;

import com.example.common.dto.ShippingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShippingProducer {

    private static final Logger log = LoggerFactory.getLogger(ShippingProducer.class);

    private final KafkaTemplate<String, Object> kafka;
    private final String sentTopic;

    public ShippingProducer(KafkaTemplate<String, Object> kafka,
                            @Value("${app.kafka.topics.sent}") String sentTopic) {
        this.kafka = kafka;
        this.sentTopic = sentTopic;
    }

    public void publish(String orderId, String tracking) {
        var ev = new ShippingEvent(orderId, true, tracking);
        kafka.send(sentTopic, orderId, ev);
        log.info("[SHIPPING] Sent SENT -> orderId={} tracking={}", orderId, tracking);
    }
}
