package com.app.finhub_orchestrator.service.controller

import com.app.finhub_orchestrator.service.producer.KafkaProducerService
import lombok.RequiredArgsConstructor
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
class MessageController (val producerService: KafkaProducerService) {


    @GetMapping("/hello")
    fun sendMessage(): String? {
        producerService.send("message")
        return "Message sent to Kafka"
    }
}