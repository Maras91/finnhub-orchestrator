package com.app.finnhub.orchestrator.client

import com.app.finnhub.orchestrator.dto.NeededMetrics
import com.app.finnhub.orchestrator.dto.SaveSymbolRequest
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PostExchange
import reactor.core.publisher.Mono


@HttpExchange
interface dataRecorderClient {

    @PostExchange("/api/data/company")
    fun saveStockInfo(@RequestBody saveStockRequest: NeededMetrics?): Mono<Void>


    @PostExchange("/api/data/symbol")
    fun saveSymbol(@RequestBody saveStockRequest: SaveSymbolRequest?): Mono<Void>


}