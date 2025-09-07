package util;

import java.util.Optional;

public class CommonUtils {

    public static <T extends Enum<T>> T fromEnumName(String name, Class<T> enumClazz) {
        return Optional.ofNullable(name)
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .map(String::toUpperCase)
            .map(enumName -> {
                try {
                    return Enum.valueOf(enumClazz, enumName);
                } catch (IllegalArgumentException e) {
                    return null;
                }
            })
            .orElse(null);
    }

}
