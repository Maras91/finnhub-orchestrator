package com.app.finnhub.orchestrator.service

import com.app.finnhub.orchestrator.config.property.KafkaProperties
import org.apache.kafka.clients.producer.ProducerRecord
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.kafka.sender.KafkaSender
import reactor.kafka.sender.SenderRecord
import java.io.BufferedReader
import java.io.InputStreamReader

@Service
class MessagesGenerator(
    private val kafkaProperties: KafkaProperties,
    val kafkaSender: KafkaSender<String, String>
) {

    fun sendSymbolsToKafka(): Flux<String> {
        val resource: ClassPathResource = ClassPathResource("symbols.txt")

        val recordsFlux = Flux.using(
            { BufferedReader(InputStreamReader(resource.inputStream)) },
            { reader -> Flux.fromStream(reader.lines()) },
            { it.close() }
        )
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { symbol ->
                SenderRecord.create(
                    ProducerRecord<String, String>(kafkaProperties.topic, symbol),
                    symbol
                )
            }

        return kafkaSender.send(recordsFlux)
            .map { it.correlationMetadata() }
    }
}