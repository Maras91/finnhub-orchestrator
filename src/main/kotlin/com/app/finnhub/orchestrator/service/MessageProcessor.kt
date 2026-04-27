package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.ratelimiter.RateLimiterRegistry
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono


@Service
class MessageProcessor (
    val finnhubAdapterClient: FinnhubAdapterClient,
    val finnhubDataRecorderClient: FinnhubDataRecorderClient,
    val rateLimiterRegistry: RateLimiterRegistry,
    val circuitBreakerRegistry: CircuitBreakerRegistry
) {

    fun process(message: String) : Mono<String?> {
        println("Received message: $message")
        val rateLimiter = rateLimiterRegistry.rateLimiter("finnhub")
        val circuitBreaker = circuitBreakerRegistry.circuitBreaker("finnhub")
        return Mono.defer {
            finnhubAdapterClient.getCompanyMetric(message)
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(RateLimiterOperator.of(rateLimiter))
        }
        .flatMap {
            finnhubDataRecorderClient.saveStockInfo(it)
        }
    }
}