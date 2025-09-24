package com.example.orders.consumer;

import com.example.common.dto.PaymentEvent;
import com.example.common.model.OrderStatus;
import com.example.orders.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultListener.class);
    private final OrderService orders;

    public PaymentResultListener(OrderService orders) {
        this.orders = orders;
    }

    @KafkaListener(
            topics = "${app.topics.payed-orders:payed_orders}",
            groupId = "${spring.application.name:orders-service}",
            containerFactory = "paymentEventListenerFactory"
    )
    public void onPayment(PaymentEvent evt) {
        log.info("[ORDERS] <- payment result: {}", evt);
        OrderStatus next = evt.isSuccess() ? OrderStatus.PAYED : OrderStatus.CANCELLED;
        orders.updateStatus(evt.getOrderId(), next);
    }
}
