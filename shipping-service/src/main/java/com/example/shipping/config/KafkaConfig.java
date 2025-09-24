package com.example.shipping.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.payed}") String payed;
    @Value("${app.kafka.topics.sent}") String sent;
    @Value("${app.kafka.topics.dltSuffix}") String dltSuffix;
    @Value("${app.kafka.partitions}") int partitions;
    @Value("${app.kafka.replicationFactor}") int rf;
    @Value("${app.kafka.concurrency}") int concurrency;

    @Bean
    NewTopic sentTopic() {
        return TopicBuilder.name(sent).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic payedDLT() {
        return TopicBuilder.name(payed + dltSuffix).partitions(partitions).replicas(rf).build();
    }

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
                (record, ex) -> new TopicPartition(payed + dltSuffix, record.partition())
        );

        var backoff = new ExponentialBackOff(500L, 2.0);
        backoff.setMaxElapsedTime(5_000L);

        f.setCommonErrorHandler(new DefaultErrorHandler(recoverer, backoff));
        return f;
    }
}
