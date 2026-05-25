package com.app.finnhub.orchestrator.config

import com.app.finnhub.orchestrator.config.property.KafkaProperties
import io.github.oshai.kotlinlogging.KotlinLogging
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverOptions

@Configuration
class ReactiveKafkaReceiverConfig (
    private val kafkaProperties: KafkaProperties
){
    private val logger = KotlinLogging.logger {}
    @Bean
    fun kafkaReceiver(): KafkaReceiver<String, String> {

        val props = mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to kafkaProperties.bootstrapServers,
            ConsumerConfig.GROUP_ID_CONFIG to kafkaProperties.groupId,
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to kafkaProperties.consumer.autoOffsetReset,
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to kafkaProperties.consumer.enableAutoCommit
        )

        val options = ReceiverOptions.create<String, String>(props)
            .subscription(listOf(kafkaProperties.topic))
            .addAssignListener {
                logger.info { "Partitions assigned: $it" }
            }
            .addRevokeListener {
                logger.warn { "Partitions revoked: $it" }
            }

        return KafkaReceiver.create(options)
    }
}