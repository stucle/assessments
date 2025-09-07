package com.currency.helper.validator;

import com.currency.domain.exception.ClientErrorException;
import com.currency.helper.cons.CurrencyConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RequestInterceptor implements HandlerInterceptor {

    private final DateFormatValidator dateFormatValidator;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Optional.ofNullable(dateFormatValidator.validateAndParseTime(
                request.getParameter(CurrencyConstants.ParameterAndField.START_DATE),
                request.getParameter(CurrencyConstants.ParameterAndField.END_DATE)))
            .map(pair -> {
                if (!pair[0].isBefore(pair[1])) {
                    throw new ClientErrorException("Start date must be before end date");
                }
                return pair;
            })
            .ifPresentOrElse(
                pair -> {
                    request.setAttribute(CurrencyConstants.ParameterAndField.START_DATE, pair[0]);
                    request.setAttribute(CurrencyConstants.ParameterAndField.END_DATE, pair[1]);
                },
                () -> {
                    throw new ClientErrorException("Invalid date format");
                }
            );
        return true;
    }

}
