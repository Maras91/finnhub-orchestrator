package com.app.finnhub.orchestrator.config

import com.app.finnhub.orchestrator.client.FinnhubClientAdapter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.support.WebClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory

@Configuration
class FinnhubConfig (
    @Value("\${app.config.finnhub.base-url}") private val baseUrl: String,
){
    @Bean
    fun finnhubClient(builder: WebClient.Builder): FinnhubClientAdapter {

        val webClient = builder
            .baseUrl(baseUrl)
            .build()

        val factory = HttpServiceProxyFactory
            .builderFor(WebClientAdapter.create(webClient))
            .build()

        return factory.createClient(FinnhubClientAdapter::class.java)
    }
}