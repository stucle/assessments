package com.currency.controller;

import com.currency.domain.dto.v1.ExchangeRateDetail;
import com.currency.domain.dto.v1.FetcherResponse;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.service.FetcherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import com.currency.TestUtils;

@ExtendWith(MockitoExtension.class)
class ExchangeRateControllerTest {

    @Mock
    private FetcherService fetcherService;

    @InjectMocks
    private ExchangeRateController exchangeRateController;

    private SupportedCurrency baseCurrency;
    private String startDate;
    private String endDate;

    @BeforeEach
    void setUp() {
        baseCurrency = SupportedCurrency.USD;
        startDate = "2025-01-12";
        endDate = "2025-01-13";
    }

    @Test
    @DisplayName("Should successfully fetch exchange rates")
    void shouldSuccessfullyFetchExchangeRates() {
        // Given
        List<ExchangeRateDetail> mockResponse = Arrays.asList(
            createMockExchangeRateDetail("USD", "EUR", "0.85", "2025-01-12"),
            createMockExchangeRateDetail("USD", "CHF", "0.92", "2025-01-12")
        );
        FetcherResponse expectedResponse = new FetcherResponse(mockResponse);
        
        when(fetcherService.fetch(eq(baseCurrency), eq(startDate), eq(endDate)))
            .thenReturn(expectedResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(baseCurrency, startDate, endDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().response()).hasSize(2);
        assertThat(response.getBody().response()).isEqualTo(mockResponse);
        
        verify(fetcherService, times(1)).fetch(baseCurrency, startDate, endDate);
    }

    @Test
    @DisplayName("Should handle empty response from service")
    void shouldHandleEmptyResponseFromService() {
        // Given
        FetcherResponse emptyResponse = new FetcherResponse(Collections.emptyList());
        
        when(fetcherService.fetch(eq(baseCurrency), eq(startDate), eq(endDate)))
            .thenReturn(emptyResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(baseCurrency, startDate, endDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().response()).isEmpty();
        
        verify(fetcherService, times(1)).fetch(baseCurrency, startDate, endDate);
    }

    @Test
    @DisplayName("Should handle different base currencies")
    void shouldHandleDifferentBaseCurrencies() {
        // Given
        SupportedCurrency eurBase = SupportedCurrency.EUR;
        List<ExchangeRateDetail> mockResponse = Arrays.asList(
            createMockExchangeRateDetail("EUR", "USD", "1.18", "2025-01-12")
        );
        FetcherResponse expectedResponse = new FetcherResponse(mockResponse);
        
        when(fetcherService.fetch(eq(eurBase), eq(startDate), eq(endDate)))
            .thenReturn(expectedResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(eurBase, startDate, endDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().response()).hasSize(1);
        
        verify(fetcherService, times(1)).fetch(eurBase, startDate, endDate);
    }

    @Test
    @DisplayName("Should handle different date formats")
    void shouldHandleDifferentDateFormats() {
        // Given
        String differentStartDate = "2025-02-15";
        String differentEndDate = "2025-02-20";
        List<ExchangeRateDetail> mockResponse = Arrays.asList(
            createMockExchangeRateDetail("USD", "VND", "24500.00", "2025-02-15")
        );
        FetcherResponse expectedResponse = new FetcherResponse(mockResponse);
        
        when(fetcherService.fetch(eq(baseCurrency), eq(differentStartDate), eq(differentEndDate)))
            .thenReturn(expectedResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(baseCurrency, differentStartDate, differentEndDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().response()).hasSize(1);
        
        verify(fetcherService, times(1)).fetch(baseCurrency, differentStartDate, differentEndDate);
    }

    @Test
    @DisplayName("Should handle CHF base currency")
    void shouldHandleCHFBaseCurrency() {
        // Given
        SupportedCurrency chfBase = SupportedCurrency.CHF;
        List<ExchangeRateDetail> mockResponse = Arrays.asList(
            createMockExchangeRateDetail("CHF", "USD", "1.09", "2025-01-12")
        );
        FetcherResponse expectedResponse = new FetcherResponse(mockResponse);
        
        when(fetcherService.fetch(eq(chfBase), eq(startDate), eq(endDate)))
            .thenReturn(expectedResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(chfBase, startDate, endDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().response()).hasSize(1);
        
        verify(fetcherService, times(1)).fetch(chfBase, startDate, endDate);
    }

    @Test
    @DisplayName("Should handle VND base currency")
    void shouldHandleVNDBaseCurrency() {
        // Given
        SupportedCurrency vndBase = SupportedCurrency.VND;
        List<ExchangeRateDetail> mockResponse = Arrays.asList(
            createMockExchangeRateDetail("VND", "USD", "0.000041", "2025-01-12")
        );
        FetcherResponse expectedResponse = new FetcherResponse(mockResponse);
        
        when(fetcherService.fetch(eq(vndBase), eq(startDate), eq(endDate)))
            .thenReturn(expectedResponse);

        // When
        ResponseEntity<FetcherResponse> response = exchangeRateController
            .fetchExchangeRateV1(vndBase, startDate, endDate);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().response()).hasSize(1);
        
        verify(fetcherService, times(1)).fetch(vndBase, startDate, endDate);
    }

    @Test
    @DisplayName("Should verify service interaction with correct parameters")
    void shouldVerifyServiceInteractionWithCorrectParameters() {
        // Given
        FetcherResponse mockResponse = new FetcherResponse(Collections.emptyList());
        when(fetcherService.fetch(any(), any(), any())).thenReturn(mockResponse);

        // When
        exchangeRateController.fetchExchangeRateV1(baseCurrency, startDate, endDate);

        // Then
        verify(fetcherService, times(1)).fetch(baseCurrency, startDate, endDate);
        verifyNoMoreInteractions(fetcherService);
    }

    private ExchangeRateDetail createMockExchangeRateDetail(String base, String quote, String rate, String date) {
        return TestUtils.createExchangeRateDetail(base, quote, rate, date);
    }
}
