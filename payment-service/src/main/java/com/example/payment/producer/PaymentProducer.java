package com.example.payment.producer;

import com.example.common.dto.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
public class PaymentProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String payedTopic;

    public PaymentProducer(KafkaTemplate<String, Object> kafkaTemplate,
                           @Value("${app.kafka.topics.payed}") String payedTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.payedTopic = payedTopic;
    }

    public void sendPayment(PaymentEvent event) {
        log.info("[PAYMENT-PRODUCER] sending PaymentEvent: {}", event);
        kafkaTemplate.send(payedTopic, event.getOrderId(), event);
    }
}
