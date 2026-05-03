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
    val circuitBreakerRegistry: CircuitBreakerRegistry,
    val companyEvaluator: CompanyEvaluator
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
            if ((it?.marketCapitalization ?: 0.0) < 1000) {
                println("The $message is not big enough capitalization is:")
                println(it?.marketCapitalization ?: 0.0)
                Mono.just("Not enough capitalization")
            } else{
                val score = companyEvaluator.calculateScore(it)
                if(score>=60) {
                    if (score>=80) {
                        println("The $message has very high score!")
                    }
                    finnhubDataRecorderClient.saveStockInfo(it)
                } else {
                    println("The $message is not enough score:")
                    println(score)
                    Mono.just("Not enough score")
                }
            }

        }
    }
}