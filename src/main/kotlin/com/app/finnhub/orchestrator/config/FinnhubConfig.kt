package com.app.finnhub.orchestrator.config

import com.app.finnhub.orchestrator.client.FinnhubAdapterClient
import com.app.finnhub.orchestrator.client.FinnhubDataRecorderClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.support.WebClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory

@Configuration
class FinnhubConfig (
    @Value("\${app.config.finnhub.adapter.base-url}") private val adapterUrl: String,
    @Value("\${app.config.finnhub.recorder.base-url}") private val recorderUrl: String
){
    @Bean
    fun finnhubAdapterClient(builder: WebClient.Builder): FinnhubAdapterClient {
        val webClient = builder
            .baseUrl(adapterUrl)
            .build()

        val factory = HttpServiceProxyFactory
            .builderFor(WebClientAdapter.create(webClient))
            .build()

        return factory.createClient(FinnhubAdapterClient::class.java)
    }

    @Bean
    fun finnhubDataRecorderClient(builder: WebClient.Builder): FinnhubDataRecorderClient {
        val webClient = builder
            .baseUrl(recorderUrl)
            .build()

        val factory = HttpServiceProxyFactory
            .builderFor(WebClientAdapter.create(webClient))
            .build()

        return factory.createClient(FinnhubDataRecorderClient::class.java)
    }
}