package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.dto.NeededMetrics
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.math.BigDecimal

class CompanyEvaluatorTests {

    val companyEvaluator: CompanyEvaluator = CompanyEvaluator()

    @ParameterizedTest
    @MethodSource("metricsProvider")
    fun `should calculate correct score`(
        metrics: NeededMetrics,
        expectedRange: IntRange
    ) {
        val score = companyEvaluator.calculateScore(metrics)
        assertTrue(score in expectedRange) {
            "Score=$score for ${metrics.marketTicker} expected in $expectedRange"
        }
    }

    companion object {

        private val perfectCompany = NeededMetrics(
            marketTicker = "PERF",
            peAnnual = BigDecimal("10"),
            pb = BigDecimal("2"),
            debtVsEquityAnnual = 0.3,
            roeTTM = BigDecimal("25"), // 25%
            roe5Y = BigDecimal("22"),
            currentDividendYieldTTM = 3.0, // 3%
            payoutRatioTTM = BigDecimal("40"),
            marketCapitalization = 50_000.0,
            revenueGrowth = BigDecimal("15"), // 15%
            cashFlow = BigDecimal("5.0"),
            operatingMargin = BigDecimal("25") // 25%
        )

        private val valueTrap = NeededMetrics(
            marketTicker = "TRAP",
            peAnnual = BigDecimal("6"), // super tanio
            pb = BigDecimal("0.8"),
            debtVsEquityAnnual = 3.0, // duży dług
            roeTTM = BigDecimal("3"), // słaby ROE
            roe5Y = BigDecimal("2"),
            currentDividendYieldTTM = 12.0, // podejrzanie wysoka
            payoutRatioTTM = BigDecimal("150"),
            marketCapitalization = 2_000.0,
            revenueGrowth = BigDecimal("-10"), // spadek
            cashFlow = BigDecimal("-1.0"), // brak cash
            operatingMargin = BigDecimal("2") // niska marża
        )

        private val fakeProfit = NeededMetrics(
            marketTicker = "FAKE",
            peAnnual = BigDecimal("5"), // wygląda świetnie
            pb = BigDecimal("1.0"),
            debtVsEquityAnnual = 0.8,
            roeTTM = BigDecimal("30"), // wysoki
            roe5Y = BigDecimal("8"), // historycznie słaby
            currentDividendYieldTTM = 2.0,
            payoutRatioTTM = BigDecimal("9"),
            marketCapitalization = 10_000.0,
            revenueGrowth = BigDecimal("-5"), // spadek
            cashFlow = BigDecimal("-2.0"), // 🚨 brak cash
            operatingMargin = BigDecimal("5")
        )

        private val growthStock = NeededMetrics(
            marketTicker = "GROW",
            peAnnual = BigDecimal("30"), // drogo
            pb = BigDecimal("6"),
            debtVsEquityAnnual = 0.2,
            roeTTM = BigDecimal("18"),
            roe5Y = BigDecimal("15"),
            currentDividendYieldTTM = 0.0,
            payoutRatioTTM = BigDecimal("0.0"),
            marketCapitalization = 100_000.0,
            revenueGrowth = BigDecimal("25"), // 🚀
            cashFlow = BigDecimal("3.0"),
            operatingMargin = BigDecimal("18")
        )

        private val badCompany = NeededMetrics(
            marketTicker = "BAD",
            peAnnual = BigDecimal("100"),
            pb = BigDecimal("10"),
            debtVsEquityAnnual = 5.0,
            roeTTM = BigDecimal("-20"),
            roe5Y = BigDecimal("-10"),
            currentDividendYieldTTM = 0.0,
            payoutRatioTTM = BigDecimal("0.0"),
            marketCapitalization = 500.0,
            revenueGrowth = BigDecimal("-30"),
            cashFlow = BigDecimal("-5.0"),
            operatingMargin = BigDecimal("-10")
        )
        @JvmStatic
        fun metricsProvider() = listOf(
            Arguments.of(perfectCompany,
                80..100),
            Arguments.of(valueTrap,
                0..40),
            Arguments.of(fakeProfit,
                30..60),
            Arguments.of(growthStock,
                50..70),
            Arguments.of(badCompany,
                0..20)
        )
    }
}