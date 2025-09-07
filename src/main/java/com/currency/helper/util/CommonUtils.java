package com.currency.helper.util;

import com.currency.domain.enumeration.SupportedCurrency;
import lombok.experimental.UtilityClass;

import java.util.Arrays;

@UtilityClass
public class CommonUtils {

    public SupportedCurrency fromName(String name) {
        return Arrays.stream(SupportedCurrency.values())
            .filter(currency -> currency.name().equals(name))
            .findFirst()
            .orElse(null);
    }

}
