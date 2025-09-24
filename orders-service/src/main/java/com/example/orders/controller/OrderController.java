package com.example.orders.controller;

import com.example.common.dto.OrderEvent;
import com.example.common.model.OrderStatus;
import com.example.orders.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderEvent> create(@RequestBody Map<String, Object> body) {
        String userId = (String) body.getOrDefault("userId", "u1");
        double amount = ((Number) body.getOrDefault("amount", 0)).doubleValue();
        String orderId = (String) body.getOrDefault("orderId", "o-" + System.currentTimeMillis());
        return ResponseEntity.ok(service.create(orderId, userId, amount));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> status(@PathVariable String id) {
        OrderStatus st = service.getStatus(id);
        return ResponseEntity.ok(Map.of(
                "orderId", id,
                "status", st == null ? "UNKNOWN" : st.name()
        ));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> update(@PathVariable String id, @RequestParam String status) {
        service.updateStatus(id, OrderStatus.valueOf(status));
        return ResponseEntity.noContent().build();
    }
}
