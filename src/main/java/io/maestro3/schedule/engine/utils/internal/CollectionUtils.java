package io.maestro3.schedule.engine.utils.internal;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public final class CollectionUtils {

    private CollectionUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static boolean isEmpty(final Collection<?> collection) {
        return Optional.ofNullable(collection).map(Collection::isEmpty).orElse(true);
    }

    public static boolean isNotEmpty(final Collection<?> collection) {
        return !isEmpty(collection);
    }

    public static boolean isEmpty(final Map<?, ?> collection) {
        return Optional.ofNullable(collection).map(Map::isEmpty).orElse(true);
    }
}
