package com.app.finhub_orchestrator.service.consumer


import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class KafkaConsumerService (
) {
    @KafkaListener(topics = ["\${app.kafka.topic}"]
        , groupId = "\${spring.kafka.consumer.group-id}"
    )
    fun listenCompanyTopic(message: String?) {
        println("Received message: $message")
    }
}