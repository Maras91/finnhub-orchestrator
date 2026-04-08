package com.app.finnhub.orchestrator.consumer

import com.app.finnhub.orchestrator.service.MessageProcessor
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class KafkaConsumerService (
    val messageProcessor: MessageProcessor
) {
    @KafkaListener(topics = ["\${app.kafka.topic}"]
        , groupId = "\${spring.kafka.consumer.group-id}"
    )
    fun listenCompanyTopic(message: String?) {
        if(message != null) {
            messageProcessor.process(message).subscribe(
                { result -> println("OK: $result") },
                { error -> println("ERROR: ${error.message}") }
            )
        } else {
            println("received message was null")
        }
    }
}