package com.currency.helper.mapper;

import com.currency.domain.dto.v1.ExchangeRateDetail;
import com.currency.domain.dto.v2.CurrencyRelatedResponse;
import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.TimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CurrencyInfoMapper {

    private BigDecimal from(String input) {
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String from(BigDecimal input) {
        return Optional.ofNullable(input)
            .map(BigDecimal::toString)
            .orElse(null);
    }

    public CurrencyEntity toEntity(ExchangeRateDetail erd) {
        var entityBuilder = CurrencyEntity.builder()
            .baseCurrency(erd.baseCurrency())
            .quoteCurrency(erd.quoteCurrency())
            .averageBid(from(erd.averageBid()))
            .averageAsk(from(erd.averageAsk()))
            .highBid(from(erd.highBid()))
            .highAsk(from(erd.highAsk()))
            .lowBid(from(erd.lowBid()))
            .lowAsk(from(erd.lowAsk()))
            .closeTime(TimeFormatter.ISO.convert(erd.closeTime()));
        return entityBuilder.build();
    }

    public CurrencyRelatedResponse.QuoteRate quoteRate(CurrencyEntity entity) {
        return new CurrencyRelatedResponse.QuoteRate(
            entity.getQuoteCurrency(),
            from(entity.getAverageBid()),
            from(entity.getAverageAsk()),
            from(entity.getHighBid()),
            from(entity.getHighAsk()),
            from(entity.getLowBid()),
            from(entity.getLowAsk()),
            TimeFormatter.CUSTOM.convert(entity.getCloseTime()));
    }

    public ExchangeRateDetail toDto(CurrencyEntity entity) {
        return new ExchangeRateDetail(
            entity.getBaseCurrency(),
            entity.getQuoteCurrency(),
            from(entity.getAverageBid()),
            from(entity.getAverageAsk()),
            from(entity.getHighBid()),
            from(entity.getHighAsk()),
            from(entity.getLowBid()),
            from(entity.getLowAsk()),
            TimeFormatter.CUSTOM.convert(entity.getCloseTime()));
    }

}
