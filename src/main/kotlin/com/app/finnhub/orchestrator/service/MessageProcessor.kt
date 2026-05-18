package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import io.github.oshai.kotlinlogging.KotlinLogging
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
    final val rateLimiterRegistry: RateLimiterRegistry,
    final val circuitBreakerRegistry: CircuitBreakerRegistry,
    val companyEvaluator: CompanyEvaluator
) {

    private val logger = KotlinLogging.logger {}
    private val rateLimiter = rateLimiterRegistry.rateLimiter("finnhub")
    private val circuitBreaker = circuitBreakerRegistry.circuitBreaker("finnhub")

    fun process(message: String) : Mono<String?> {
        logger.info { "Received message: $message" }
        return Mono.defer {
            finnhubAdapterClient.getCompanyMetric(message)
                .transformDeferred(RateLimiterOperator.of(rateLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
        }
        .flatMap {
            if ((it?.marketCapitalization ?: 0.0) < 1000) {
                logger.info{"The $message is not big enough capitalization is: ${it?.marketCapitalization ?: 0.0}"}
                Mono.just("Not enough capitalization")
            } else{
                val score = companyEvaluator.calculateScore(it)
                if(score>=60) {
                    logger.info{ "The $message will be send to save" }
                    it?.score =score
                    finnhubDataRecorderClient.saveStockInfo(it)
                } else {
                    logger.info {"The $message is not enough score: $score" }
                    Mono.just("Not enough score")
                }
            }
        }
    }
}