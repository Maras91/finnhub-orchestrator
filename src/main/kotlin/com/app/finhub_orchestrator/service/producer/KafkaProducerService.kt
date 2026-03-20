package com.app.finhub_orchestrator.service.producer

import lombok.RequiredArgsConstructor
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate

import org.springframework.stereotype.Service

@Service
@RequiredArgsConstructor
class KafkaProducerService(
    val kafkaTemplate: KafkaTemplate<String, String>,
    @Value("\${app.kafka.topic}") val topic: String
) {
    fun send(message: String?) {
        kafkaTemplate.send(topic, message)
    }
}