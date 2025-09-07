package com.currency.service.impl;

import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.repository.CurrencyRepository;
import com.currency.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;

    @Override
    public List<CurrencyEntity> loadByBaseInTimeRange(
            SupportedCurrency base,
            LocalDateTime beginTime,
            LocalDateTime endTime) {
        return List.of();
    }

    @Override
    public List<CurrencyEntity> loadByBaseAndQuoteInTimeRange(
            SupportedCurrency base,
            SupportedCurrency quote,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return currencyRepository.findByBaseCurrencyAndQuoteCurrencyAndCloseTimeBetweenOrderByBaseCurrencyAsc(
            base, quote, startDate, endDate);
    }

    private Set<CurrencyEntity> save(Set<CurrencyEntity> currencies) {
        return new HashSet<>(currencyRepository.saveAll(currencies));
    }

    @Override
    public Set<CurrencyEntity> saveAndSyncCurrencyRates(
            SupportedCurrency baseCurrency,
            SupportedCurrency quoteCurrency,
            LocalDateTime beginTime,
            LocalDateTime endTime,
            List<CurrencyEntity> syncingCurrencies) {
        var existingCurrencies = new HashSet<>(loadByBaseAndQuoteInTimeRange(baseCurrency, quoteCurrency, beginTime, endTime));
        existingCurrencies.addAll(syncingCurrencies);
        return save(existingCurrencies);
    }

    @Override
    public int deleteCurrencies(
            SupportedCurrency base,
            SupportedCurrency quote,
            LocalDateTime from,
            LocalDateTime to) {
        log.info("Looking currency rate(s) by base = {}, quote {} from {} to {}",
            base, quote, from, to);
        Set<Long> currencyIds = currencyRepository.scalarInRange(
            base.name(), quote.name(), from, to);
        if (CollectionUtils.isEmpty(currencyIds)) {
            log.info("Deleting currency rate(s) with ids {}", currencyIds);
            return currencyRepository.deleteCurrencyEntitiesByIdIn(currencyIds);
        } else {
            log.info("No currency found by base = {}, quote {} from {} to {}",
                base, quote, from, to);
        }
        return 0;
    }

}
