package com.app.finnhub.orchestrator.consumer


import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import com.app.finnhub.orchestrator.dto.SaveStockRequest
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class KafkaConsumerService (
    val finnhubAdapterClient: FinnhubAdapterClient,
    val finnhubDataRecorderClient: FinnhubDataRecorderClient
) {
    @KafkaListener(topics = ["\${app.kafka.topic}"]
        , groupId = "\${spring.kafka.consumer.group-id}"
    )
    fun listenCompanyTopic(message: String?) {
        //TODO odpalanie blokowe poprawic!!!
        println("Received message: $message")
        val result = finnhubAdapterClient.getCompanyProfile(message).block()
        finnhubDataRecorderClient
            .saveStockInfo(SaveStockRequest(message ?: "",result?.currentPrice ?: BigDecimal("0"))).block()
        println("Data from adapter: $result")
    }
}