package com.app.finnhub.orchestrator.controller

import com.app.finnhub.orchestrator.dto.SaveSymbolRequest
import com.app.finnhub.orchestrator.service.FinnhubMessagesGenerator
import com.app.finnhub.orchestrator.service.PolygonMessagesGenerator
import lombok.RequiredArgsConstructor
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux


@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
class MessageController (
    val finnhubMessageGenerator : FinnhubMessagesGenerator,
    val polygonMessagesGenerator: PolygonMessagesGenerator
) {

    @GetMapping("/finnhub")
    fun sendMessageFromFinnhub() : Flux<String> {
       return finnhubMessageGenerator.sendSymbolsToKafka()
    }

    @GetMapping("/polygon")
    fun sendMessageFromPolygon() : Flux<SaveSymbolRequest> {
        return polygonMessagesGenerator.fetchSymbols()
    }
}