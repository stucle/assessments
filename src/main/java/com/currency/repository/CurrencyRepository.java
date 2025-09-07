package com.currency.repository;

import com.currency.domain.entity.CurrencyEntity;
import com.currency.domain.enumeration.SupportedCurrency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface CurrencyRepository extends JpaRepository<CurrencyEntity, Long> {

    List<CurrencyEntity> findByBaseCurrencyAndQuoteCurrencyAndCloseTimeBetweenOrderByBaseCurrencyAsc(
            SupportedCurrency baseCurrency,
            SupportedCurrency quoteCurrency,
            LocalDateTime closeTimeAfter,
            LocalDateTime closeTimeBefore);

    List<CurrencyEntity> findByBaseCurrencyAndCloseTimeBetweenOrderByBaseCurrencyAsc(
            SupportedCurrency baseCurrency,
            LocalDateTime closeTimeAfter,
            LocalDateTime closeTimeBefore);

    int deleteCurrencyEntitiesByIdIn(Collection<Long> ids);

    @Query(
        value = """
            SELECT id
            FROM currency
            WHERE close_time >= :begin
            AND close_time <= :end
            AND base_currency = :base
            AND quote_currency = :quote
            """,
        nativeQuery = true)
    Set<Long> scalarInRange(
            @Param("base") String base,
            @Param("quote") String quote,
            @Param("begin") LocalDateTime begin,
            @Param("end") LocalDateTime end);

}
