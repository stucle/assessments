package com.currency.service;

import com.currency.domain.dto.v1.FetcherResponse;
import com.currency.domain.enumeration.SupportedCurrency;

// Fetch currency rates from external API
public interface FetcherService {

    FetcherResponse fetch(SupportedCurrency baseCurrency, String startDate, String endDate);

}
