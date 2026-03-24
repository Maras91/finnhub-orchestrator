package com.app.finnhub.orchestrator.consumer


import com.app.finnhub.orchestrator.client.FinnhubClientAdapter
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class KafkaConsumerService (
    val finnhubClientAdapter: FinnhubClientAdapter
) {
    @KafkaListener(topics = ["\${app.kafka.topic}"]
        , groupId = "\${spring.kafka.consumer.group-id}"
    )
    fun listenCompanyTopic(message: String?) {
        println("Received message: $message")
        val result = finnhubClientAdapter.getCompanyProfile(message).block()
        println("Data from adapter: $result")
    }
}