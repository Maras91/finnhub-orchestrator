package com.app.finnhub.orchestrator.config

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.ratelimiter.RateLimiterRegistry
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class Resilience4jConfig {
    @Bean
    fun rateLimiterRegistry(): RateLimiterRegistry =
        RateLimiterRegistry.ofDefaults()

    @Bean
    fun circuitBreakerRegistry(): CircuitBreakerRegistry =
        CircuitBreakerRegistry.ofDefaults()
}