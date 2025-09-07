package com.currency.domain.enter;

import com.currency.domain.enumeration.SupportedCurrency;

public record CurrencyBean(SupportedCurrency quoteCurrency, String dataType) {
}
