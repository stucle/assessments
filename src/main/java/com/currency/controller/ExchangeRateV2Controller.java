package com.currency.controller;

import com.currency.domain.dto.error.ClientError;
import com.currency.domain.dto.v2.CurrencyRelatedResponse;
import com.currency.domain.dto.v2.FetcherResponseV2;
import com.currency.domain.enter.CurrencyBean;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.helper.cons.CurrencyConstants;
import com.currency.helper.mapper.CurrencyInfoMapper;
import com.currency.helper.validator.DateFormatValidator;
import com.currency.service.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

import static com.currency.helper.cons.CurrencyConstants.ParameterAndField.START_DATE;
import static com.currency.helper.cons.CurrencyConstants.ParameterAndField.END_DATE;

@Tag(name = "Exchange Rate V2 provided by middleware system")
@RequestMapping(CurrencyConstants.ApiPath.PATH_VERSION_2)
@Controller
@RequiredArgsConstructor
public class ExchangeRateV2Controller {

    private final CurrencyBean defaultValues;

    private final CurrencyInfoMapper currencyInfoMapper;

    private final DateFormatValidator dateFormatValidator;

    private final CurrencyService currencyService;

    @Operation(
        summary = "Fetch exchange rates",
        description = "Returns exchange rates for a given base currency and date range")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved exchange rates",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = FetcherResponseV2.class))),
        @ApiResponse(
            responseCode = "400",
            description = "Error request",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ClientError.class))),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    })
    @GetMapping(CurrencyConstants.ApiPath.CURRENCY_ENDPOINT)
    public ResponseEntity<FetcherResponseV2> fetchExchangeRateV2(
            @Parameter(
                description = "Base currency code",
                example = "USD",
                required = true)
            @RequestParam(value = "base")
            SupportedCurrency baseCurrency,

            @Parameter(
                description = "Start date in YYYY/MM/dd HH:mm:ss format",
                example = "2025/08/19 12:21:33",
                required = true)
            @RequestParam(value = "start_date")
            String startDate,

            @Parameter(
                description = "End date in YYYY/MM/dd HH:mm:ss format",
                example = "2025/09/02 12:21:33",
                required = true)
            @RequestParam(value = "end_date")
            String endDate,
            HttpServletRequest request) {
        return ResponseEntity.ok(new FetcherResponseV2(
                currencyService.loadByBaseAndQuoteInTimeRange(
                        baseCurrency,
                        defaultValues.quoteCurrency(),
                        (LocalDateTime) request.getAttribute(START_DATE),
                        (LocalDateTime) request.getAttribute(END_DATE)
                ).stream()
                .map(currencyInfoMapper::toDto)
                .toList()
        ));
    }

    @GetMapping(CurrencyConstants.ApiPath.CURRENCY_RELATED)
    public ResponseEntity<CurrencyRelatedResponse> getCurrencyRelatedInformation(
            @Parameter(
                description = "Base currency code",
                example = "USD",
                required = true)
            @RequestParam(value = "base")
            SupportedCurrency currency,

            @Parameter(
                description = "Request date in YYYY-MM-dd format",
                example = "2025-08-19",
                required = true)
            @RequestParam(value = "date")
            String date) {
        LocalDateTime[] range = toRange(date);
        ;
        return ResponseEntity.ok(
            new CurrencyRelatedResponse(
                currency,
                date,
                currencyService.loadByBaseInTimeRange(currency, range[0], range[1])
                    .stream()
                    .map(currencyInfoMapper::quoteRate)
                    .toList()));
    }

    private LocalDateTime[] toRange(String date) {
        LocalDateTime endRange = dateFormatValidator.parse(date);
        return new LocalDateTime[] {endRange.minusDays(1), endRange};
    }

}
