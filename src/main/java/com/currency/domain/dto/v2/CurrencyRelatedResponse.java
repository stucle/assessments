package com.currency.domain.dto.v2;

import com.currency.domain.enumeration.SupportedCurrency;

import java.util.List;

public record CurrencyRelatedResponse(
    SupportedCurrency base,
    String date,
    List<QuoteRate> quotes) {

    public record QuoteRate(
        SupportedCurrency quote,
        String averageBid,
        String averageAsk,
        String highBid,
        String highAsk,
        String lowBid,
        String lowAsk,
        String closeTime) {
    }

}
