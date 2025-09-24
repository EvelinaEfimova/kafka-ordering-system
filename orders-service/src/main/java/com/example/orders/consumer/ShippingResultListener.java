package com.example.orders.consumer;

import com.example.common.dto.ShippingEvent;
import com.example.common.model.OrderStatus;
import com.example.orders.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShippingResultListener {

    private static final Logger log = LoggerFactory.getLogger(ShippingResultListener.class);
    private final OrderService orders;

    public ShippingResultListener(OrderService orders) {
        this.orders = orders;
    }

    @KafkaListener(
            topics = "${app.topics.sent-orders:sent_orders}",
            groupId = "${spring.application.name:orders-service}",
            containerFactory = "shippingEventListenerFactory"
    )
    public void onShipped(ShippingEvent evt) {
        log.info("[ORDERS] <- shipping result: {}", evt);
        if (evt.isSuccess()) {
            orders.updateStatus(evt.getOrderId(), OrderStatus.SENT);
        } else {
            log.warn("[ORDERS] shipping failed for orderId={}, tracking={}", evt.getOrderId(), evt.getTracking());
        }
    }
}
