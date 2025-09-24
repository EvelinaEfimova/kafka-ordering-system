package com.example.orders.config;

import com.example.common.dto.PaymentEvent;
import com.example.common.dto.ShippingEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrap;

    @Value("${app.kafka.concurrency:3}")
    private int concurrency;

    private Map<String, Object> baseProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return props;
    }

    @Bean
    public ConsumerFactory<String, PaymentEvent> paymentEventConsumerFactory() {
        JsonDeserializer<PaymentEvent> deser = new JsonDeserializer<>(PaymentEvent.class, false);
        deser.addTrustedPackages("com.example.common.dto");
        return new DefaultKafkaConsumerFactory<>(
                baseProps(),
                new StringDeserializer(),
                deser
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentEvent> paymentEventListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, PaymentEvent> f =
                new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(paymentEventConsumerFactory());
        f.setConcurrency(concurrency);

        ExponentialBackOffWithMaxRetries backoff = new ExponentialBackOffWithMaxRetries(3);
        backoff.setInitialInterval(500);
        backoff.setMultiplier(2.0);
        backoff.setMaxInterval(2000);
        CommonErrorHandler eh = new DefaultErrorHandler(backoff);
        f.setCommonErrorHandler(eh);
        return f;
    }

    @Bean
    public ConsumerFactory<String, ShippingEvent> shippingEventConsumerFactory() {
        JsonDeserializer<ShippingEvent> deser = new JsonDeserializer<>(ShippingEvent.class, false);
        deser.addTrustedPackages("com.example.common.dto");
        return new DefaultKafkaConsumerFactory<>(
                baseProps(),
                new StringDeserializer(),
                deser
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ShippingEvent> shippingEventListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, ShippingEvent> f =
                new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(shippingEventConsumerFactory());
        f.setConcurrency(concurrency);

        ExponentialBackOffWithMaxRetries backoff = new ExponentialBackOffWithMaxRetries(3);
        backoff.setInitialInterval(500);
        backoff.setMultiplier(2.0);
        backoff.setMaxInterval(2000);
        CommonErrorHandler eh = new DefaultErrorHandler(backoff);
        f.setCommonErrorHandler(eh);
        return f;
    }
}
