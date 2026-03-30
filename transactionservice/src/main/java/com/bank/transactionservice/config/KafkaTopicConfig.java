package com.bank.transactionservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String SAGA_TOPIC = "saga-transaction-topic";

    @Bean
    public NewTopic sagaTopic() {
        return TopicBuilder.name(SAGA_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
