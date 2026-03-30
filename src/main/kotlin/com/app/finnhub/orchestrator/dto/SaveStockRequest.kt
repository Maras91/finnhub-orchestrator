package com.app.finnhub.orchestrator.dto

import java.math.BigDecimal

class SaveStockRequest (
    val symbol: String,
    val price: BigDecimal
) {

}