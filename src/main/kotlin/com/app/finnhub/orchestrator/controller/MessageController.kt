package com.app.finnhub.orchestrator.controller

import com.app.finnhub.orchestrator.producer.KafkaProducerService
import lombok.RequiredArgsConstructor
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
class MessageController (val producerService: KafkaProducerService) {


    @GetMapping("/hello")
    fun sendMessage(): String? {
        producerService.send("AAPL")
        return "Message sent to Kafka"
    }
}