package com.currency.helper.cons;

public interface CurrencyConstants {

    interface ParameterAndField {
        String START_DATE = "start_date";
        String END_DATE = "end_date";
    }

    interface ApiPath {
        String PATH_VERSION_1 = "/v1/exchange-rate";
        String PATH_VERSION_2 = "/v2/exchange-rate";

        String CURRENCY_ENDPOINT = "/currencies";
        String CURRENCY_RELATED = "/related-currencies";
    }

}
