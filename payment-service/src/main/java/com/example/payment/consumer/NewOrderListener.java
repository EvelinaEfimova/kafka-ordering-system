package com.example.payment.consumer;

import com.example.common.dto.OrderEvent;
import com.example.payment.service.PaymentProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NewOrderListener {
    private static final Logger log = LoggerFactory.getLogger(NewOrderListener.class);

    private final PaymentProcessor paymentProcessor;

    public NewOrderListener(PaymentProcessor paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    @KafkaListener(
            topics = "${app.topics.new-orders:new_orders}",
            containerFactory = "orderEventListenerFactory",
            groupId = "${spring.application.name:payment-service}"
    )
    public void onOrder(OrderEvent event) {
        log.info("[PAYMENT] received order: {}", event);
        try {
            paymentProcessor.process(event);
            log.info("[PAYMENT] processed orderId={} amount={}", event.getOrderId(), event.getAmount());
        } catch (Exception e) {
            log.error("[PAYMENT] unexpected error while processing orderId={}: {}", event.getOrderId(), e.getMessage(), e);
        }
    }
}
