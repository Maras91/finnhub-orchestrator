package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono


@Service
class MessageProcessor (
    val finnhubAdapterClient: FinnhubAdapterClient,
    val finnhubDataRecorderClient: FinnhubDataRecorderClient
) {

    fun process(message: String) : Mono<String?> {
        println("Received message: $message")
        return finnhubAdapterClient.getCompanyMetric(message).flatMap {
            finnhubDataRecorderClient
                .saveStockInfo(it)
        }
    }
}