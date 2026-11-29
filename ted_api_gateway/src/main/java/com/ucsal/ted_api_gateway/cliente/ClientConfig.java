package com.ucsal.ted_api_gateway.cliente;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
class ClientConfig {

    /** Builder comum (@Primary): e o que o proprio Gateway usa para o proxy. Nao pode ser balanceado de novo. */
    @Bean
    @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /** Builder balanceado: so os Clients usam, para chamar http://<nome-no-eureka>/... */
    @Bean
    @LoadBalanced
    @Qualifier("lb")
    RestClient.Builder lbRestClientBuilder() {
        return RestClient.builder();
    }
}
