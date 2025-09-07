package com.currency.domain.dto.v1;

import com.currency.domain.enumeration.SupportedCurrency;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ExchangeRateDetail(
    @JsonProperty("base_currency")
    SupportedCurrency baseCurrency,

    @JsonProperty("quote_currency")
    SupportedCurrency quoteCurrency,

    @JsonProperty("average_bid")
    String averageBid,

    @JsonProperty("average_ask")
    String averageAsk,

    @JsonProperty("high_bid")
    String highBid,

    @JsonProperty("high_ask")
    String highAsk,

    @JsonProperty("low_bid")
    String lowBid,

    @JsonProperty("low_ask")
    String lowAsk,

    @JsonProperty("close_time")
    String closeTime) {
}
