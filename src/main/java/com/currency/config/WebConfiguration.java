package com.currency.config;

import com.currency.helper.validator.RequestInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static com.currency.helper.cons.CurrencyConstants.ApiPath.CURRENCY_ENDPOINT;
import static com.currency.helper.cons.CurrencyConstants.ApiPath.PATH_VERSION_1;
import static com.currency.helper.cons.CurrencyConstants.ApiPath.PATH_VERSION_2;

@Configuration
@RequiredArgsConstructor
public class WebConfiguration implements WebMvcConfigurer {

    private final RequestInterceptor requestInterceptor;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        StringBuilder fetchV1Endpoint = new StringBuilder(contextPath)
            .append(PATH_VERSION_1)
            .append(CURRENCY_ENDPOINT);
        StringBuilder fetchV2Endpoint =  new StringBuilder(contextPath)
            .append(PATH_VERSION_2)
            .append(CURRENCY_ENDPOINT);
        registry.addInterceptor(requestInterceptor)
            .addPathPatterns(fetchV1Endpoint.toString(), fetchV2Endpoint.toString());
    }

}
