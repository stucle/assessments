package com.currency.service.job;

import com.currency.domain.dto.v1.FetcherResponse;
import com.currency.domain.enter.CurrencyBean;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.domain.enumeration.TimeFormatter;
import com.currency.helper.mapper.CurrencyInfoMapper;
import com.currency.helper.validator.DateFormatValidator;
import com.currency.service.CurrencyService;
import com.currency.service.FetcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "application-config.job",
    name = "scraping-enabled",
    havingValue = "true")
public class SynchronizationScheduler {

    private final CurrencyBean defaultValues;

    private final DateFormatValidator dateFormatValidator;

    private final CurrencyInfoMapper currencyInfoMapper;

    private final FetcherService fetcherService;

    private final CurrencyService currencyService;

    @PatchMapping("/sync")
    public ResponseEntity<?> triggerJob(
            @RequestParam(value = "start_date") String startDate,
            @RequestParam(value = "end_date") String endDate) {
        return Optional.ofNullable(dateFormatValidator.validateAndParseString(startDate, endDate))
            .map(pair -> {
                scrapAndSyncCurrencies(
                    defaultValues.quoteCurrency(),
                    new Parameters(startDate, endDate, null, null, defaultValues.quoteCurrency()));
                return ResponseEntity.ok(String.format("Syncing from %s to %s", startDate, endDate));
            }).orElse(ResponseEntity.badRequest().build());
    }

    @Scheduled(cron = "${application-config.job.scraping-schedule}")
    public void scrap() {
        var endRange = LocalDateTime.now();
        String today = TimeFormatter.ISO.convert(endRange);
        var beginRange = endRange.minusDays(1);
        String yesterday = TimeFormatter.ISO.convert(beginRange);
        log.info("Start to sync of currency rates from {} to {}", yesterday, today);
        scrapAndSyncCurrencies(
            defaultValues.quoteCurrency(),
            new Parameters(
                yesterday,
                today,
                beginRange,
                endRange,
                defaultValues.quoteCurrency()));
        log.info("Finish to sync of currency rates from {} to {}", yesterday, today);
    }

    // scrapping all supported currencies
    private void scrapAndSyncCurrencies(SupportedCurrency quote, Parameters params) {
        Arrays.stream(SupportedCurrency.values())
            .filter(baseCurrency -> !baseCurrency.equals(quote))
            .forEach(baseCurrency -> scrapAndSyncPerCurrency(baseCurrency, params));
    }

    // scrapping the particular currency
    private void scrapAndSyncPerCurrency(SupportedCurrency baseCurrency, Parameters params) {
        String startDate = params.startDate();
        String endDate = params.endDate();
        try {
            Optional.ofNullable(fetcherService.fetch(baseCurrency, startDate, endDate))
                .map(FetcherResponse::response)
                .stream()
                .flatMap(List::stream)
                .map(currencyInfoMapper::toEntity)
                .collect(Collectors.collectingAndThen(
                    Collectors.toList(),
                    list
                    -> currencyService.saveAndSyncCurrencyRates(
                            baseCurrency,
                            params.quote(),
                            params.beginTime(),
                            params.finishTime(),
                            list)));
        } catch (Exception e) {
            log.error("Error occurred while scraping currency rates for {} from {} to {}",
                baseCurrency, startDate, endDate, e);
        }
    }

    record Parameters(
        String startDate,
        String endDate,
        LocalDateTime beginTime,
        LocalDateTime finishTime,
        SupportedCurrency quote) {
    }

}
