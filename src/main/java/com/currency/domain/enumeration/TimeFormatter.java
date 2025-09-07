package com.currency.domain.enumeration;

import com.currency.helper.util.IDateTimeConverter;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
public enum TimeFormatter implements IDateTimeConverter {

    ISO {
        @Override
        public LocalDateTime convert(String input) {
            return ISO.getCore().parse(input, LocalDateTime::from);
        }

        @Override
        public String convert(LocalDateTime time) {
            return ISO.getCore().format(time);
        }
    },
    CUSTOM {
        @Override
        public LocalDateTime convert(String input) {
            return CUSTOM.getCore().parse(input, LocalDateTime::from);
        }

        @Override
        public String convert(LocalDateTime time) {
            return CUSTOM.getCore().format(time);
        }
    },
    DATE {
        @Override
        public LocalDateTime convert(String input) {
            return DATE.getCore().parse(input, LocalDateTime::from);
        }

        @Override
        public String convert(LocalDateTime time) {
            return DATE.getCore().format(time);
        }
    },
    ;

    private DateTimeFormatter core;

    public TimeFormatter core(DateTimeFormatter core) {
        this.core = core;
        return this;
    }

}
