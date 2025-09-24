package com.example.orders.store;

import com.example.common.model.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryOrderStore {

    private final Map<String, OrderStatus> store = new ConcurrentHashMap<>();

    public void put(String orderId, OrderStatus status) {
        if (orderId == null) return;
        store.put(orderId, status);
    }

    public void updateStatus(String orderId, OrderStatus status) {
        if (orderId == null) return;
        store.put(orderId, status);
    }

    public OrderStatus get(String orderId) {
        return store.get(orderId);
    }

    public OrderStatus findStatus(String orderId) {
        return store.get(orderId);
    }
}
