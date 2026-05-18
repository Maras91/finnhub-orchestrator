package com.app.finnhub.orchestrator.consumer

import com.app.finnhub.orchestrator.config.property.KafkaProperties
import com.app.finnhub.orchestrator.service.MessageProcessor
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.annotation.PostConstruct
import lombok.extern.slf4j.Slf4j
import org.apache.kafka.clients.producer.ProducerRecord
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.publisher.Mono
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.sender.KafkaSender
import reactor.kafka.sender.SenderRecord
import reactor.util.retry.Retry
import java.time.Duration

@Service
class KafkaConsumerService (
    private val receiver: KafkaReceiver<String, String>,
    private val kafkaSender: KafkaSender<String, String>,
    private val kafkaProperties: KafkaProperties,
    private val messageProcessor: MessageProcessor
) {
    private val logger = KotlinLogging.logger {}
    @PostConstruct
    fun consume() {
        receiver.receive()
            .concatMap({ record ->
                messageProcessor.process(record.value())
                    .delayElement(Duration.ofMillis(500))
                    .retryWhen(
                        Retry.fixedDelay(5, Duration.ofSeconds(2))
                            .filter {
                                it is WebClientResponseException.TooManyRequests
                            }
                            .doBeforeRetry { retrySignal ->

                                logger.warn {
                                    """
                                    Finnhub 429 retry:
                                    ticker=${record.value()}
                                    retryAttempt=${retrySignal.totalRetries() + 1}
                                    failure=${retrySignal.failure().message}
                                    """.trimIndent()
                                }
                            }
                    )
                    .onErrorResume { error ->
                        logger.warn { "DLQ: ${record.value()} reason: ${error.message}" }
                        sendToDlq(record.value())
                            .then(
                                Mono.fromRunnable {
                                    record.receiverOffset().acknowledge()
                                }
                            )
                    }
                    .doOnSuccess {
                        record.receiverOffset().acknowledge()
                    }
                    .doOnError {
                        logger.error { "Error: ${it.message}" }
                    }
            }, kafkaProperties.concurrency)

            .subscribe(
                {},
                { error -> logger.error{ "FATAL ERROR: ${error.message}" } }
            )
    }


    fun sendToDlq(message: String): Mono<Void> {

        val producerRecord = ProducerRecord<String, String>(
            kafkaProperties.dlqTopic,
            message
        )

        val senderRecord =
            SenderRecord.create(
                producerRecord,
                message
            )

        return kafkaSender.send(Mono.just(senderRecord))
            .then()
    }
}