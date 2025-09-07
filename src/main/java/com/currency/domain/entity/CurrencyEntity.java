package com.currency.domain.entity;

import com.currency.domain.enumeration.SupportedCurrency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "currency",
    indexes = {
        @Index(
            name = "idx_base_quote",
            columnList = "base_currency, quote_currency"),
        @Index(
            name = "idx_close_time_currency",
            columnList = "close_time, base_currency, quote_currency")})
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(
    onlyExplicitlyIncluded = true,
    callSuper = false)
@SuperBuilder(toBuilder = true)
public class CurrencyEntity extends BaseEntity<Long> {

    @Column(name = "base_currency")
    @Enumerated(EnumType.STRING)
    private SupportedCurrency baseCurrency;

    @Column(name = "quote_currency")
    @Enumerated(EnumType.STRING)
    private SupportedCurrency quoteCurrency;

    @Column(name = "average_bid")
    private BigDecimal averageBid;

    @Column(name ="average_ask")
    private BigDecimal averageAsk;

    @Column(name ="high_bid")
    private BigDecimal highBid;

    @Column(name ="high_ask")
    private BigDecimal highAsk;

    @Column(name ="low_bid")
    private BigDecimal lowBid;

    @Column(name ="low_ask")
    private BigDecimal lowAsk;

    @Column(name ="close_time")
    private LocalDateTime closeTime;

}
