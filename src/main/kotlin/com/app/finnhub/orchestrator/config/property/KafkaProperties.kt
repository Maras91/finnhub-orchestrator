package com.app.finnhub.orchestrator.config.property

import lombok.Data
import org.springframework.boot.context.properties.ConfigurationProperties


@ConfigurationProperties(prefix = "kafka")
//@Component
@Data
class KafkaProperties(
    val bootstrapServers: String,
    val groupId: String,
    val topic: String,
    val consumer: ConsumerProperties,
    val concurrency: Int,
    val dlqTopic: String
) {
}