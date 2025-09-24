package com.example.notifications.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.sent}") String sent;
    @Value("${app.kafka.topics.dltSuffix}") String dltSuffix;
    @Value("${app.kafka.concurrency}") int concurrency;

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            KafkaTemplate<String, Object> template
    ) {
        var f = new ConcurrentKafkaListenerContainerFactory<String, Object>();
        f.setConsumerFactory(consumerFactory);
        f.setConcurrency(concurrency);

        var recoverer = new DeadLetterPublishingRecoverer(
                template,
                (record, ex) -> new TopicPartition(sent + dltSuffix, record.partition())
        );

        f.setCommonErrorHandler(new DefaultErrorHandler(recoverer, new FixedBackOff(500L, 3)));
        return f;
    }
}
