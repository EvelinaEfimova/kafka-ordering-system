package com.example.shipping.service;

import com.example.common.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
public class ShippingProcessor {

    private static final Logger log = LoggerFactory.getLogger(ShippingProcessor.class);
    private final Random rnd = new Random();
    private final double failRate;

    public ShippingProcessor(@Value("${SHIPPING_FAIL_RATE:0.0}") double failRate) {
        this.failRate = failRate;
    }

    public String ship(OrderEvent order) {
        if (rnd.nextDouble() < failRate) {
            log.warn("[SHIPPING] FAIL order={}", order.getOrderId());
            throw new RuntimeException("Shipping error");
        }
        String tracking = "TRK-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("[SHIPPING] OK order={} tracking={}", order.getOrderId(), tracking);
        return tracking;
    }
}
