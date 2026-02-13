package io.maestro3.schedule.engine.utils.internal;

import java.util.Optional;

public final class StringUtils {

    private StringUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static boolean isBlank(final String value) {
        return Optional.ofNullable(value).map(String::isBlank).orElse(true);
    }

    public static boolean isNotBlank(final String value) {
        return !isBlank(value);
    }
}
