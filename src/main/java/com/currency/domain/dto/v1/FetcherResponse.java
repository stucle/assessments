package com.currency.domain.dto.v1;

import java.util.List;

public record FetcherResponse(List<ExchangeRateDetail> response) {
}
