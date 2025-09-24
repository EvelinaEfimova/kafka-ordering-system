package com.example.notifications.consumer;

import com.example.common.dto.ShippingEvent;
import com.example.notifications.service.Notifier;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class SentOrderListener {

    private final Notifier notifier;

    public SentOrderListener(Notifier notifier) {
        this.notifier = notifier;
    }

    @KafkaListener(
            topics = "#{ '${app.kafka.topics.sent}' }",
            containerFactory = "kafkaListenerFactory"
    )
    public void onSent(@Payload ShippingEvent ev) {
        if (!ev.isSuccess()) {
            throw new RuntimeException("Bad shipping event");
        }
        notifier.notifyUser(ev.getOrderId(), ev.getTracking());
    }
}
