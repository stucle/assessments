package com.currency.service.impl;

import com.currency.domain.dto.v1.ExchangeRateDetail;
import com.currency.domain.dto.v1.FetcherResponse;
import com.currency.domain.enter.CurrencyBean;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.service.FetcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FetcherServiceImpl implements FetcherService {

    @Value("${application-config.public-uri}")
    private String baseUri;

    private final RestTemplate restTemplate;

    private final HttpHeaders httpHeaders;

    private final CurrencyBean defaultValues;

    @Override
    public FetcherResponse fetch(SupportedCurrency baseCurrency, String startDate, String endDate) {
        List<ExchangeRateDetail> empty = Collections.emptyList();
        URI uri = UriComponentsBuilder.fromUriString(baseUri)
            .queryParam("base", baseCurrency.name())
            .queryParam("quote", defaultValues.quoteCurrency().name())
            .queryParam("data_type", "chart")
            .queryParam("start_date", startDate)
            .queryParam("end_date", endDate)
            .build()
            .toUri();
        StringBuilder logs = new StringBuilder("Fetching rate from ")
            .append(uri)
            .append(";\n");
        try {
            ResponseEntity<FetcherResponse> response = restTemplate.exchange(
                uri,
                HttpMethod.GET,
                new HttpEntity<>(httpHeaders),
                FetcherResponse.class);
            logs.append("Response: ")
                .append(response)
                .append(";\n");
            if (response.hasBody()) {
                log.info(logs.toString());
                return response.getBody();
            }
        } catch (ResourceAccessException e) {
            logs.append("ResourceAccessException: ").append(e.getMessage());
            log.warn(logs.toString());
        }
        return new FetcherResponse(empty);
    }

}
