package com.example.orders.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.new}") String newOrders;
    @Value("${app.kafka.topics.payed}") String payedOrders;
    @Value("${app.kafka.topics.sent}") String sentOrders;
    @Value("${app.kafka.topics.dltSuffix}") String dltSuffix;
    @Value("${app.kafka.partitions}") int partitions;
    @Value("${app.kafka.replicationFactor}") int rf;

    @Bean
    NewTopic newOrdersTopic() {
        return TopicBuilder.name(newOrders).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic payedOrdersTopic() {
        return TopicBuilder.name(payedOrders).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic sentOrdersTopic() {
        return TopicBuilder.name(sentOrders).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic newOrdersDLT() {
        return TopicBuilder.name(newOrders + dltSuffix).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic payedOrdersDLT() {
        return TopicBuilder.name(payedOrders + dltSuffix).partitions(partitions).replicas(rf).build();
    }

    @Bean
    NewTopic sentOrdersDLT() {
        return TopicBuilder.name(sentOrders + dltSuffix).partitions(partitions).replicas(rf).build();
    }
}
