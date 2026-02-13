package io.maestro3.schedule.engine.utils.internal;

import org.quartz.CronExpression;

public final class CronUtils {

    private CronUtils() {
        throw new UnsupportedOperationException("Class is not designed for an instantiation");
    }

    public static boolean isValidExpression(final String cron) {
        return CronExpression.isValidExpression(cron);
    }
}
