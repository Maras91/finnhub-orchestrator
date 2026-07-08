package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.dataRecorderClient
import com.app.finnhub.orchestrator.dto.PolygonTicker
import com.app.finnhub.orchestrator.dto.SaveSymbolRequest
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

import java.time.Duration

@Service
class PolygonMessagesGenerator (
    private val finnhubAdapterClient: FinnhubAdapterClient,
    private val dataRecorderClient: dataRecorderClient
){
    private val logger = KotlinLogging.logger {}
    fun fetchSymbols(): Flux<SaveSymbolRequest> {
        return finnhubAdapterClient.getTrinketsFromPolygon()
            .flatMapMany { Flux.fromIterable(it) }
            .concatMap { polygonTicker ->
                Mono.delay(Duration.ofSeconds(1))
                    .then(mapToStockSymbolRequest(polygonTicker))
            }
            .flatMap { request ->
                dataRecorderClient.saveSymbol(request)
                    .thenReturn(request)
            }
            .doOnNext {
                logger.info {
                    "Ticker=${it.symbol}, exchange=${it.mic}"
                }
            }
            .doOnError {
                logger.error(it) { "Polygon error" }
            }
    }

    private fun mapToStockSymbolRequest(tickerDto: PolygonTicker?) : Mono<SaveSymbolRequest> {
        val ticker = tickerDto?.ticker
        if (ticker.isNullOrBlank()) {
            return Mono.empty()
        }
        return finnhubAdapterClient.getSymbolInfo(ticker)
            .filter { it.type.equals("Common Stock") }
            .map {
                it.symbol
            }
            .collectList()
            .map { candidateSymbols ->
                SaveSymbolRequest(
                    symbol = tickerDto.ticker,
                    candidateFinnhubSymbols = candidateSymbols,
                    mic = tickerDto.primaryExchange,
                    provider = "Polygon",
                    stockType = "Common Stock"
                )
            }
    }
}