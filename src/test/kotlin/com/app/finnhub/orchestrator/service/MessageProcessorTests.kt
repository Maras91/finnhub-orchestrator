package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import com.app.finnhub.orchestrator.dto.NeededMetrics
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.ratelimiter.RateLimiterConfig
import io.github.resilience4j.ratelimiter.RateLimiterRegistry
import io.github.resilience4j.ratelimiter.RequestNotPermitted
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import reactor.core.publisher.Mono
import reactor.test.StepVerifier
import java.time.Duration

class MessageProcessorTests {

    private lateinit var finnhubAdapterClient: FinnhubAdapterClient
    private lateinit var finnhubDataRecorderClient: FinnhubDataRecorderClient

    private lateinit var rateLimiterRegistry: RateLimiterRegistry
    private lateinit var circuitBreakerRegistry: CircuitBreakerRegistry

    private lateinit var service: MessageProcessor

    private lateinit var neededMetrics: NeededMetrics
    @BeforeEach
    fun setup() {
        finnhubAdapterClient = mockk()
        finnhubDataRecorderClient = mockk()

        val rlConfig = RateLimiterConfig.custom()
            .limitForPeriod(1)
            .limitRefreshPeriod(Duration.ofSeconds(2))
            .timeoutDuration(Duration.ZERO)
            .build()

        val cbConfig = CircuitBreakerConfig.custom()
            .slidingWindowSize(2)
            .failureRateThreshold(50f)
            .waitDurationInOpenState(Duration.ofSeconds(10))
            .build()

        rateLimiterRegistry = RateLimiterRegistry.of(rlConfig)
        circuitBreakerRegistry = CircuitBreakerRegistry.of(cbConfig)

        service = MessageProcessor(
            finnhubAdapterClient,
            finnhubDataRecorderClient,
            rateLimiterRegistry,
            circuitBreakerRegistry,
            CompanyEvaluator()
        )

        neededMetrics = NeededMetrics("DATA",
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        )
    }

    @Test
    fun `should process successfully`() {
        every { finnhubAdapterClient.getCompanyMetric(any()) } returns Mono.just(neededMetrics)
        every { finnhubDataRecorderClient.saveStockInfo(any()) } returns Mono.just("OK")

        StepVerifier.create(service.process("AAPL"))
            .expectNext("OK")
            .verifyComplete()

        verify(exactly = 1) { finnhubAdapterClient.getCompanyMetric("AAPL") }
        verify(exactly = 1) { finnhubDataRecorderClient.saveStockInfo(neededMetrics) }
    }

    @Test
    fun `should block when rate limit exceeded`() {
        every { finnhubAdapterClient.getCompanyMetric(any()) } returns Mono.just(neededMetrics)
        every { finnhubDataRecorderClient.saveStockInfo(any()) } returns Mono.just("OK")

        val first = service.process("AAPL")
        val second = service.process("AAPL")

        StepVerifier.create(first)
            .expectNext("OK")
            .verifyComplete()

        StepVerifier.create(second)
            .expectError(RequestNotPermitted::class.java)
            .verify()
    }

    @Test
    fun `should open circuit breaker after failures`() {
        every { finnhubAdapterClient.getCompanyMetric(any()) } returns Mono.error(RuntimeException("fail"))

        StepVerifier.create(service.process("AAPL"))
            .expectError()
            .verify()

        Thread.sleep(2100)

        StepVerifier.create(service.process("AAPL"))
            .expectError()
            .verify()

        Thread.sleep(2100)

        // teraz CB powinien być OPEN
        StepVerifier.create(service.process("AAPL"))
            .expectError(CallNotPermittedException::class.java)
            .verify()
    }

    @Test
    fun `should call adapter multiple times when failing`() {
        every { finnhubAdapterClient.getCompanyMetric(any()) } returns Mono.error(RuntimeException("fail"))

        StepVerifier.create(service.process("AAPL"))
            .expectError()
            .verify()

        verify(atLeast = 1) { finnhubAdapterClient.getCompanyMetric("AAPL") }
    }

}