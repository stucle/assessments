package com.currency.controller;

import com.currency.domain.dto.v1.FetcherResponse;
import com.currency.domain.dto.error.ClientError;
import com.currency.domain.enumeration.SupportedCurrency;
import com.currency.helper.cons.CurrencyConstants;
import com.currency.service.FetcherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Exchange Rate V1")
@RequestMapping(CurrencyConstants.ApiPath.PATH_VERSION_1)
@Controller
@RequiredArgsConstructor
public class ExchangeRateController {

    private final FetcherService fetcherService;

    @Operation(
        summary = "Fetch exchange rates",
        description = "Returns exchange rates for a given base currency and date range")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved exchange rates",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = FetcherResponse.class))),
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
    public ResponseEntity<FetcherResponse> fetchExchangeRateV1(
            @Parameter(
                description = "Base currency code",
                example = "USD",
                required = true)
            @RequestParam(value = "base")
            SupportedCurrency baseCurrency,

            @Parameter(
                description = "Start date in YYYY-MM-DD format",
                example = "2025-01-12",
                required = true)
            @RequestParam(value = "start_date")
            String startDate,

            @Parameter(
                description = "End date in YYYY-MM-DD format",
                example = "2025-01-13",
                required = true)
            @RequestParam(value = "end_date")
            String endDate) {
        return ResponseEntity.ok(fetcherService.fetch(baseCurrency, startDate, endDate));
    }

}
