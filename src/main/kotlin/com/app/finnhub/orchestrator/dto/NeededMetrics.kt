package com.app.finnhub.orchestrator.dto

import java.math.BigDecimal

class NeededMetrics (
    val marketTicker: String,
    val peAnnual: BigDecimal?,
    val pb: BigDecimal?,
    val debtVsEquityAnnual: Double?,
    val roeTTM: BigDecimal?,
    val roe5Y: BigDecimal?,
    val currentDividendYieldTTM: Double?,
    val payoutRatioTTM: BigDecimal?,
    val marketCapitalization: Double?,
    val revenueGrowth: BigDecimal?,
    val cashFlow: BigDecimal?,
    val operatingMargin : BigDecimal?
){
    var score: Int = 0
}