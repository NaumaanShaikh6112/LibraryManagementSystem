package com.airtribe.library.util;

import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Provides a consistently formatted java.util.logging.Logger for the application.
 */
public final class LoggerUtil {
    private static final Logger ROOT_LOGGER = Logger.getLogger("com.airtribe.library");

    static {
        ROOT_LOGGER.setUseParentHandlers(false);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new Formatter() {
            @Override
            public String format(LogRecord record) {
                return String.format("[%s] %s - %s%n",
                        record.getLevel().getName(),
                        record.getLoggerName(),
                        formatMessage(record));
            }
        });
        ROOT_LOGGER.addHandler(handler);
        ROOT_LOGGER.setLevel(Level.INFO);
    }

    private LoggerUtil() {
    }

    public static Logger getLogger(Class<?> clazz) {
        Logger logger = Logger.getLogger(clazz.getName());
        logger.setParent(ROOT_LOGGER);
        return logger;
    }
}
