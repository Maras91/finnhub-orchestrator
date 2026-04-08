package com.app.finnhub.orchestrator.client

import com.app.finnhub.orchestrator.dto.NeededMetrics
import com.app.finnhub.orchestrator.dto.SaveStockRequest
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PostExchange
import reactor.core.publisher.Mono


@HttpExchange
interface FinnhubDataRecorderClient {

    @PostExchange("/api/data/save")
    fun saveStockInfo(@RequestBody saveStockRequest: NeededMetrics?): Mono<String?>

}