package com.app.finnhub.orchestrator.dto

import lombok.Builder

@Builder
class StockPriceInformation(
    val currentPrice: Double,
    val highPriceOfTheDay: Double,
    val lowPriceOfTheDay: Double,
    val openPriceOfTheDay: Double,
    val previousClosePrice: Double
) {
}