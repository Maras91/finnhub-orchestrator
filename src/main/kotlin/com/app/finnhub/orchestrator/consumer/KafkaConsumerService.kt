package com.app.finnhub.orchestrator.consumer

import com.app.finnhub.orchestrator.config.property.KafkaProperties
import com.app.finnhub.orchestrator.service.MessageProcessor
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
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
class KafkaConsumerService(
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
                        Retry.backoff(5, Duration.ofSeconds(2))
                            .filter {
                                it is WebClientResponseException.TooManyRequests
                                        || it is CallNotPermittedException
                            }
                            .doBeforeRetry { retrySignal ->

                                logger.warn {
                                    """
                                Retry request:
                                ticker=${record.value()}
                                retryAttempt=${retrySignal.totalRetries() + 1}
                                failure=${retrySignal.failure().javaClass.simpleName}
                                message=${retrySignal.failure().message}
                                """.trimIndent()
                                }
                            }
                    )
                    .onErrorResume { error ->
                        when (error) {
                            is WebClientResponseException.TooManyRequests,
                            is CallNotPermittedException -> {

                                logger.warn {
                                    """
                                Transient error - NO ACK:
                                ticker=${record.value()}
                                error=${error.javaClass.simpleName}
                                message=${error.message}
                                """.trimIndent()
                                }

                                Mono.empty()
                            }

                            else -> {
                                logger.warn { "DLQ: ${record.value()} reason: ${error.message}" }
                                sendToDlq(record.value())
                                    .then(
                                        Mono.fromRunnable {
                                            record.receiverOffset().acknowledge()
                                        }
                                    )
                            }
                        }
                    }
                    .doOnSuccess {
                        record.receiverOffset().acknowledge()
                    }
            }, kafkaProperties.concurrency)

            .subscribe(
                {},
                { error -> logger.error { "FATAL ERROR: ${error.message}" } }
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