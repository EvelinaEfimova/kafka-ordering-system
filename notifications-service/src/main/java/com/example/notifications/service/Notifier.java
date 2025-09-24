package com.example.notifications.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class Notifier {

    private static final Logger log = LoggerFactory.getLogger(Notifier.class);

    public void notifyUser(String orderId, String tracking) {
        log.info("[NOTIFY] User notified: order={} tracking={}", orderId, tracking);
    }
}
