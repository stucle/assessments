package com.currency.helper.validator;

import com.currency.domain.enumeration.TimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
@RequiredArgsConstructor
public class DateFormatValidator {

    public String format(String input) {
        DateTimeFormatter dateFormatter = TimeFormatter.DATE.getCore();
        try {
            LocalDate.parse(input, dateFormatter);
            return input;
        } catch (DateTimeParseException e) {
            return LocalDateTime.parse(input, TimeFormatter.ISO.getCore())
                .format(dateFormatter);
        }
    }

    public LocalDateTime parse(String input) {
        try {
            return TimeFormatter.ISO.convert(input);
        } catch (DateTimeParseException e) {
            return TimeFormatter.DATE.convert(input);
        }
    }

    public String[] validateAndParseString(String start, String end) {
        try {
            return new String[] {
                format(start),
                format(end)
            };
        } catch (DateTimeParseException de) {
            return null;
        }
    }

    public LocalDateTime[] validateAndParseTime(String start, String end) {
        try {
            return new LocalDateTime[] {
                parse(start),
                parse(end)
            };
        } catch (DateTimeParseException de) {
            return null;
        }
    }

}
