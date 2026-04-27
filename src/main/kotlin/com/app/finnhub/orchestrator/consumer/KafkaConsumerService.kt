package com.app.finnhub.orchestrator.consumer

import com.app.finnhub.orchestrator.config.property.KafkaProperties
import com.app.finnhub.orchestrator.service.MessageProcessor
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Service
import reactor.kafka.receiver.KafkaReceiver

@Service
class KafkaConsumerService (
    private val receiver: KafkaReceiver<String, String>,
    private val kafkaProperties: KafkaProperties,
    private val messageProcessor: MessageProcessor
) {
    @PostConstruct
    fun consume() {
        receiver.receive()
            .flatMap({ record ->
                messageProcessor.process(record.value())
                    .doOnSuccess {
                        record.receiverOffset().acknowledge()
                    }
                    .doOnError {
                        println("Error: ${it.message}")
                    }
            }, kafkaProperties.concurrency)

            .subscribe()
    }
}