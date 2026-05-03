package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.dto.NeededMetrics
import java.math.BigDecimal

class CompanyEvaluator {

    fun calculateScore(companyMetrics: NeededMetrics?) : Int {
        if (companyMetrics == null){
            return 0
        }
        var score = 0
        if (companyMetrics.peAnnual != null) {
            if (companyMetrics.peAnnual <= BigDecimal(10)) {
                score += 20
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

        if (companyMetrics.currentDividendYieldTTM != null) {
            if (companyMetrics.currentDividendYieldTTM > 10)  {
                score += 0
            } else if (companyMetrics.currentDividendYieldTTM > 5) {
                score += 10
            } else if (companyMetrics.currentDividendYieldTTM > 2) {
                score += 7
            } else if (companyMetrics.currentDividendYieldTTM > 0) {
                score += 3
            }
        }
        return score
    }
}