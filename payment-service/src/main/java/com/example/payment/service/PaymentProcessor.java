package com.example.payment.service;

import com.example.common.dto.OrderEvent;
import com.example.common.dto.PaymentEvent;
import com.example.payment.producer.PaymentProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PaymentProcessor {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessor.class);

    private final PaymentProducer producer;
    private final Random random;
    private final int failRate;

    public PaymentProcessor(
            PaymentProducer producer,
            @Value("${app.payment.fail-rate:0}") int failRate
    ) {
        this.producer = producer;
        this.failRate = Math.max(0, Math.min(100, failRate));
        this.random = new Random();
        log.info("[PAYMENT] failRate={}%", this.failRate);
    }

    public void process(OrderEvent order) {
        if (order == null) {
            log.warn("[PAYMENT] received null order event");
            return;
        }

        boolean valid =
                order.getAmount() > 0.0 &&
                order.getOrderId() != null &&
                !order.getOrderId().isBlank();

        boolean success = valid && (random.nextInt(100) >= failRate);

        String reason;
        if (!valid) {
            reason = "INVALID_ORDER_DATA";
        } else if (!success) {
            reason = "PAYMENT_DECLINED";
        } else {
            reason = "OK";
        }

        PaymentEvent result = new PaymentEvent(order.getOrderId(), success, reason);

        producer.sendPayment(result);
        log.info("[PAYMENT] publish result for orderId={}, success={}, reason={}",
                result.getOrderId(), result.isSuccess(), result.getReason());
    }
}
