package com.app.finnhub.orchestrator.dto

import lombok.Builder
import java.math.BigDecimal

@Builder
class StockPriceInformation(
    val currentPrice: BigDecimal,
    val highPriceOfTheDay: Double,
    val lowPriceOfTheDay: Double,
    val openPriceOfTheDay: Double,
    val previousClosePrice: Double
) {
}