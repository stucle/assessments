package com.currency.controller;

import com.currency.domain.dto.v1.ExchangeRateDetail;
import com.currency.domain.dto.v2.CurrencyRelatedResponse;
import com.currency.domain.dto.v2.FetcherResponseV2;
import com.currency.domain.enter.CurrencyBean;
import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.helper.mapper.CurrencyInfoMapper;
import com.currency.helper.validator.DateFormatValidator;
import com.currency.service.CurrencyService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.currency.helper.cons.CurrencyConstants.ParameterAndField.END_DATE;
import static com.currency.helper.cons.CurrencyConstants.ParameterAndField.START_DATE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import com.currency.TestUtils;

@ExtendWith(MockitoExtension.class)
class ExchangeRateV2ControllerTest {

    @Mock
    private CurrencyBean defaultValues;

    @Mock
    private CurrencyInfoMapper currencyInfoMapper;

    @Mock
    private DateFormatValidator dateFormatValidator;

    @Mock
    private CurrencyService currencyService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private ExchangeRateV2Controller exchangeRateV2Controller;

    private SupportedCurrency baseCurrency;
    private String startDate;
    private String endDate;
    private String date;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private CurrencyEntity mockCurrencyEntity;
    private ExchangeRateDetail mockExchangeRateDetail;

    @BeforeEach
    void setUp() {
        baseCurrency = SupportedCurrency.USD;
        startDate = "2025/08/19 12:21:33";
        endDate = "2025/09/02 12:21:33";
        date = "2025-08-19";
        startDateTime = LocalDateTime.of(2025, 8, 18, 0, 0);
        endDateTime = LocalDateTime.of(2025, 8, 19, 0, 0);
        
        mockCurrencyEntity = createMockCurrencyEntity();
        mockExchangeRateDetail = createMockExchangeRateDetail();
    }

    private CurrencyEntity createMockCurrencyEntity() {
        return TestUtils.createCurrencyEntity();
    }

    private ExchangeRateDetail createMockExchangeRateDetail() {
        return TestUtils.createExchangeRateDetail("USD", "EUR", "0.85", "2025-08-19");
    }

    @Test
    @DisplayName("Should successfully fetch exchange rates V2")
    void shouldSuccessfullyFetchExchangeRatesV2() {
        // Given
        List<CurrencyEntity> mockEntities = Arrays.asList(mockCurrencyEntity);
        List<ExchangeRateDetail> mockDetails = Arrays.asList(mockExchangeRateDetail);
        
        when(defaultValues.quoteCurrency()).thenReturn(SupportedCurrency.EUR);
        when(request.getAttribute(START_DATE)).thenReturn(startDateTime);
        when(request.getAttribute(END_DATE)).thenReturn(endDateTime);
        when(currencyService.loadByBaseAndQuoteInTimeRange(
            eq(baseCurrency), eq(SupportedCurrency.EUR), eq(startDateTime), eq(endDateTime)))
            .thenReturn(mockEntities);
        when(currencyInfoMapper.toDto(mockCurrencyEntity)).thenReturn(mockExchangeRateDetail);

        // When
        ResponseEntity<FetcherResponseV2> response = exchangeRateV2Controller
            .fetchExchangeRateV2(baseCurrency, startDate, endDate, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().response()).hasSize(1);
        assertThat(response.getBody().response()).isEqualTo(mockDetails);
        
        verify(currencyService, times(1)).loadByBaseAndQuoteInTimeRange(
            baseCurrency, SupportedCurrency.EUR, startDateTime, endDateTime);
        verify(currencyInfoMapper, times(1)).toDto(mockCurrencyEntity);
    }

    @Test
    @DisplayName("Should handle empty response from currency service V2")
    void shouldHandleEmptyResponseFromCurrencyServiceV2() {
        // Given
        when(defaultValues.quoteCurrency()).thenReturn(SupportedCurrency.EUR);
        when(request.getAttribute(START_DATE)).thenReturn(startDateTime);
        when(request.getAttribute(END_DATE)).thenReturn(endDateTime);
        when(currencyService.loadByBaseAndQuoteInTimeRange(
            eq(baseCurrency), eq(SupportedCurrency.EUR), eq(startDateTime), eq(endDateTime)))
            .thenReturn(Collections.emptyList());

        // When
        ResponseEntity<FetcherResponseV2> response = exchangeRateV2Controller
            .fetchExchangeRateV2(baseCurrency, startDate, endDate, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().response()).isEmpty();
        
        verify(currencyService, times(1)).loadByBaseAndQuoteInTimeRange(
            baseCurrency, SupportedCurrency.EUR, startDateTime, endDateTime);
        verify(currencyInfoMapper, never()).toDto(any());
    }


    @Test
    @DisplayName("Should handle empty response for currency related information")
    void shouldHandleEmptyResponseForCurrencyRelatedInformation() {
        // Given
        when(dateFormatValidator.parse(date)).thenReturn(endDateTime);
        when(currencyService.loadByBaseInTimeRange(eq(baseCurrency), eq(startDateTime), eq(endDateTime)))
            .thenReturn(Collections.emptyList());

        // When
        ResponseEntity<CurrencyRelatedResponse> response = exchangeRateV2Controller
            .getCurrencyRelatedInformation(baseCurrency, date);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().quotes()).isEmpty();
        
        verify(dateFormatValidator, times(1)).parse(date);
        verify(currencyService, times(1)).loadByBaseInTimeRange(baseCurrency, startDateTime, endDateTime);
        verify(currencyInfoMapper, never()).quoteRate(any());
    }

    @Test
    @DisplayName("Should handle different base currencies for V2")
    void shouldHandleDifferentBaseCurrenciesForV2() {
        // Given
        SupportedCurrency eurBase = SupportedCurrency.EUR;
        List<CurrencyEntity> mockEntities = Arrays.asList(mockCurrencyEntity);
        List<ExchangeRateDetail> mockDetails = Arrays.asList(mockExchangeRateDetail);
        
        when(defaultValues.quoteCurrency()).thenReturn(SupportedCurrency.USD);
        when(request.getAttribute(START_DATE)).thenReturn(startDateTime);
        when(request.getAttribute(END_DATE)).thenReturn(endDateTime);
        when(currencyService.loadByBaseAndQuoteInTimeRange(
            eq(eurBase), eq(SupportedCurrency.USD), eq(startDateTime), eq(endDateTime)))
            .thenReturn(mockEntities);
        when(currencyInfoMapper.toDto(mockCurrencyEntity)).thenReturn(mockExchangeRateDetail);

        // When
        ResponseEntity<FetcherResponseV2> response = exchangeRateV2Controller
            .fetchExchangeRateV2(eurBase, startDate, endDate, request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().response()).hasSize(1);
        
        verify(currencyService, times(1)).loadByBaseAndQuoteInTimeRange(
            eurBase, SupportedCurrency.USD, startDateTime, endDateTime);
    }

}
