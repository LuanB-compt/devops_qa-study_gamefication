package br.com.valueprojects.gamification.competencia.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP do serviço Python. URL e timeout vêm de {@code ml.service.*}
 * (variável {@code ML_SERVICE_URL} no Docker Compose).
 */
@Configuration
public class ClassificadorMlConfig {

    @Bean
    public RestClient mlRestClient(RestClient.Builder builder,
            @Value("${ml.service.url}") String url,
            @Value("${ml.service.timeout-ms}") int timeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeoutMs);
        requestFactory.setReadTimeout(timeoutMs);
        return builder.baseUrl(url).requestFactory(requestFactory).build();
    }
}
