package com.currency.config;

import com.currency.domain.enter.CurrencyBean;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.helper.util.CommonUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
public class CurrencyConfiguration {

    @Value("${application-config.quote-currency:USD}")
    private String quoteCurrency;

    @Value("${application-config.default-type:chart}")
    private String defaultType;

    @Bean
    public CurrencyBean defaultValues() {
        return new CurrencyBean(
            Optional.ofNullable(CommonUtils.fromName(quoteCurrency))
                .orElse(SupportedCurrency.USD),
            defaultType);
    }

}
