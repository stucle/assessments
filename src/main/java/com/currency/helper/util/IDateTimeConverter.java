package com.currency.helper.util;

import java.time.LocalDateTime;

public interface IDateTimeConverter {

    default String convert(LocalDateTime time) {
        return time.toString();
    }

    default LocalDateTime convert(String input) {
        return LocalDateTime.parse(input);
    }

}
