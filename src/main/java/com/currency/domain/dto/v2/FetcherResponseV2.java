package com.currency.domain.dto.v2;

import com.currency.domain.dto.v1.ExchangeRateDetail;

import java.util.List;

public record FetcherResponseV2(List<ExchangeRateDetail> response) {
}
