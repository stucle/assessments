package com.currency;

import com.currency.domain.dto.v1.ExchangeRateDetail;
import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.helper.util.CommonUtils;

import java.time.LocalDateTime;

/**
 * Utility class for creating test data in unit tests
 */
public class TestUtils {

    /**
     * Creates a mock ExchangeRateDetail for testing
     */
    public static ExchangeRateDetail createExchangeRateDetail(String base, String quote, String rate, String date) {
        return new ExchangeRateDetail(
            CommonUtils.fromName(base),
            CommonUtils.fromName(quote),
            rate, rate, rate, rate, rate, rate,
            date);
    }

    /**
     * Creates a mock CurrencyEntity for testing
     */
    public static CurrencyEntity createCurrencyEntity() {
        return CurrencyEntity.builder()
                .baseCurrency(SupportedCurrency.USD)
                .quoteCurrency(SupportedCurrency.EUR)
                .averageBid(new java.math.BigDecimal("0.85"))
                .averageAsk(new java.math.BigDecimal("0.86"))
                .highBid(new java.math.BigDecimal("0.87"))
                .highAsk(new java.math.BigDecimal("0.88"))
                .lowBid(new java.math.BigDecimal("0.83"))
                .lowAsk(new java.math.BigDecimal("0.84"))
                .closeTime(LocalDateTime.now())
                .build();
    }

}
