package com.example.orders.service;

import com.example.common.dto.OrderEvent;
import com.example.common.model.OrderStatus;
import com.example.orders.store.InMemoryOrderStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final KafkaTemplate<String, Object> kafka;
    private final InMemoryOrderStore store;
    private final String topicNew;
    private final String partitionStrategy;

    public OrderService(
            KafkaTemplate<String, Object> kafka,
            InMemoryOrderStore store,
            @Value("${app.kafka.topics.new}") String topicNew,
            @Value("${app.kafka.partitionStrategy:key}") String partitionStrategy
    ) {
        this.kafka = kafka;
        this.store = store;
        this.topicNew = topicNew;
        this.partitionStrategy = partitionStrategy;
    }

    public OrderEvent create(String orderId, String userId, double amount) {
        OrderEvent event = new OrderEvent(orderId, userId, amount, OrderStatus.NEW);

        store.put(orderId, OrderStatus.NEW);

        if ("roundrobin".equalsIgnoreCase(partitionStrategy)) {
            kafka.send(topicNew, null, event);
        } else {
            kafka.send(topicNew, orderId, event);
        }

        log.info("[ORDERS] Sent NEW -> {}", event);
        return event;
    }

    public OrderStatus getStatus(String orderId) {
        return store.get(orderId);
    }

    public void updateStatus(String orderId, OrderStatus status) {
        store.updateStatus(orderId, status);
    }
}
