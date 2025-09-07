package com.currency.config;

import com.currency.domain.exception.ClientErrorException;
import com.currency.domain.exception.SystemErrorException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URI;
import java.util.Collections;

@Slf4j
@Configuration
public class HttpConfiguration {

    @Value("${application-config.rest-template.connect-timeout}")
    private int connectTimeout;

    @Value("${application-config.rest-template.read-timeout}")
    private int readTimeout;

    @Bean
    public RestTemplate restTemplate() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        var restTemplate = new RestTemplate(factory);
        restTemplate.setErrorHandler(new ResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                return response.getStatusCode().isError();
            }

            @Override
            public void handleError(URI url, HttpMethod method, ClientHttpResponse response) throws IOException {
                var responseCode = response.getStatusCode();
                log.warn("Error occurred while {} calling url {} response {}, details: {}",
                        method.name(),
                        url,
                        responseCode.value(),
                        response.getBody().readAllBytes());
                if (responseCode.is4xxClientError()) {
                    throw new ClientErrorException(response.getStatusText());
                }
                if (responseCode.is5xxServerError()) {
                    throw new SystemErrorException(response.getStatusText());
                }
            }
        });
        return restTemplate;
    }

    @Bean
    public HttpHeaders httpHeaders() {
        var headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return headers;
    }

}
