package com.app.finnhub.orchestrator.client

import com.app.finnhub.orchestrator.dto.NeededMetrics
import com.app.finnhub.orchestrator.dto.StockPriceInformation
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange
import reactor.core.publisher.Mono

@HttpExchange
interface FinnhubAdapterClient {
    @GetExchange("/stocks/{symbol}")
    fun getCompanyProfile(
        @PathVariable("symbol") symbol: String?
    ): Mono<StockPriceInformation>

    @GetExchange("/stock/metric/{symbol}")
    fun getCompanyMetric(
        @PathVariable("symbol") symbol: String?
    ): Mono<NeededMetrics?>
}