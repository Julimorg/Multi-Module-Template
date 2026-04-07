package com.ecommerce.infrastructure.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    private static final int PARTITIONS   = 3;
    private static final int REPLICAS     = 1;  // Tăng lên 3 khi production

    // ─── Order Topics ─────────────────────────────────
    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_CREATED)
                .partitions(PARTITIONS).replicas(REPLICAS).build();
    }

    @Bean
    public NewTopic orderStatusChangedTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_STATUS_CHANGED)
                .partitions(PARTITIONS).replicas(REPLICAS).build();
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_CANCELLED)
                .partitions(PARTITIONS).replicas(REPLICAS).build();
    }

    // ─── User Topics ──────────────────────────────────
    @Bean
    public NewTopic userRegisteredTopic() {
        return TopicBuilder.name(KafkaTopics.USER_REGISTERED)
                .partitions(PARTITIONS).replicas(REPLICAS).build();
    }

    @Bean
    public NewTopic userPasswordResetTopic() {
        return TopicBuilder.name(KafkaTopics.USER_PASSWORD_RESET)
                .partitions(1).replicas(REPLICAS).build();
    }

    // ─── Product Topics ───────────────────────────────
    @Bean
    public NewTopic productOutOfStockTopic() {
        return TopicBuilder.name(KafkaTopics.PRODUCT_OUT_OF_STOCK)
                .partitions(1).replicas(REPLICAS).build();
    }
}
