package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.dto.NeededMetrics
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class CompanyEvaluator {

    fun calculateScore(companyMetrics: NeededMetrics?) : Int {
        if (companyMetrics == null){
            return 0
        }
        var score = 0
        if (companyMetrics.peAnnual != null) {
            if (companyMetrics.peAnnual <= BigDecimal(10)) {
                score += 15
            } else if (companyMetrics.peAnnual <= BigDecimal(15)) {
                score += 10
            } else if (companyMetrics.peAnnual <= BigDecimal(20)) {
                score += 5
            }
        }
        if (companyMetrics.revenueGrowth != null) {
            if (companyMetrics.revenueGrowth > BigDecimal(15)) {
                score += 15
            } else if (companyMetrics.revenueGrowth > BigDecimal(5)) {
                score += 10
            } else if (companyMetrics.revenueGrowth >= BigDecimal(0)) {
                score += 5
            }
        }

        if (companyMetrics.cashFlow != null && companyMetrics.cashFlow > BigDecimal(0)) {
            score += 15
        }

        if (companyMetrics.operatingMargin != null) {
            if (companyMetrics.operatingMargin > BigDecimal(20)) {
                score += 10
            } else if (companyMetrics.operatingMargin > BigDecimal(10)) {
                score += 7
            } else if (companyMetrics.operatingMargin >= BigDecimal(0)) {
                score += 5
            }
        }

        if (companyMetrics.roeTTM != null) {
            if (companyMetrics.roeTTM > BigDecimal(20)) {
                score += 15
            } else if (companyMetrics.roeTTM > BigDecimal(10)) {
                score += 10
            } else if (companyMetrics.roeTTM >= BigDecimal(5)) {
                score += 5
            }
        }

        if (companyMetrics.debtVsEquityAnnual != null) {
            if (companyMetrics.debtVsEquityAnnual < 0.5)  {
                score += 15
            } else if (companyMetrics.debtVsEquityAnnual < 1) {
                score += 10
            } else if (companyMetrics.debtVsEquityAnnual < 2) {
                score += 5
            }
        }
        if (companyMetrics.currentDividendYieldTTM != null && companyMetrics.payoutRatioTTM != null) {
            score += calculateDividendScore(companyMetrics.currentDividendYieldTTM, companyMetrics.payoutRatioTTM)
        }
        return score
    }

    private fun calculateDividendScore(currentDividendYieldTTM: Double, payoutRatioTTM: BigDecimal): Int {
        if (currentDividendYieldTTM < 1 || payoutRatioTTM > BigDecimal("90")) {
            return 0
        }
        var result = 0
        if (currentDividendYieldTTM > 5) {
            result += 10
        } else if (currentDividendYieldTTM > 2) {
            result += 7
        } else if (currentDividendYieldTTM > 0) {
            result += 2
        }
        if ( payoutRatioTTM > BigDecimal("60")){
            result -= 5
        }
        if ( payoutRatioTTM < BigDecimal("40")){
            result += 5
        }
        return if (result > 0) result else 0
    }
}