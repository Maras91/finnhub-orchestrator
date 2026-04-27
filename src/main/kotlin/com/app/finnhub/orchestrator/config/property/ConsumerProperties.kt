package com.app.finnhub.orchestrator.config.property

import lombok.Data

@Data
class ConsumerProperties(
    val autoOffsetReset: String,
    val enableAutoCommit: Boolean
) {
}