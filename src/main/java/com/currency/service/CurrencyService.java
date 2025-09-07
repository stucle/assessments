package com.currency.service;

import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.SupportedCurrency;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

// Have methods to load currency rates from db
public interface CurrencyService {

    List<CurrencyEntity> loadByBaseInTimeRange(
        SupportedCurrency base,
        LocalDateTime beginTime,
        LocalDateTime endTime);

    List<CurrencyEntity> loadByBaseAndQuoteInTimeRange(
        SupportedCurrency base,
        SupportedCurrency quote,
        LocalDateTime beginTime,
        LocalDateTime endTime);

    Set<CurrencyEntity> saveAndSyncCurrencyRates(
        SupportedCurrency baseCurrency,
        SupportedCurrency quoteCurrency,
        LocalDateTime beginTime,
        LocalDateTime endTime,
        List<CurrencyEntity> syncingCurrencies);

    int deleteCurrencies(
        SupportedCurrency base,
        SupportedCurrency quote,
        LocalDateTime beginTime,
        LocalDateTime endTime);

}
