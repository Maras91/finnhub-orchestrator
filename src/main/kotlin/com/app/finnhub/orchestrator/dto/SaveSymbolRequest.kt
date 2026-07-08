package com.app.finnhub.orchestrator.dto

data class SaveSymbolRequest(
    val symbol: String?,
    val candidateFinnhubSymbols: List<String?>,
    val mic: String?,
    val provider: String?,
    val stockType: String?
) {
}