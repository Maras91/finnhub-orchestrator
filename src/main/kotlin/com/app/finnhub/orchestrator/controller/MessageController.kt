package com.app.finnhub.orchestrator.controller

import com.app.finnhub.orchestrator.service.MessagesGenerator
import lombok.RequiredArgsConstructor
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux


@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
class MessageController (
    val messageGenerator : MessagesGenerator
) {

    @GetMapping("/start")
    fun sendMessage() : Flux<String> {
       return messageGenerator.sendSymbolsToKafka()
    }
}