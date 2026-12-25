/*
 * Copyright 2012-2025 CodeLibs Project and the Others.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.codelibs.core.log;

import static org.codelibs.core.collection.ArrayUtil.asArray;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.codelibs.core.exception.ClIllegalArgumentException;
import org.codelibs.core.message.MessageFormatter;
import org.codelibs.core.misc.DisposableUtil;

/**
 * Logger interface.
 *
 * @author higa
 */
public class Logger {

    /**
     * Log output levels.
     */
    public enum LogLevel {
        /** Debug */
        DEBUG,
        /** Info */
        INFO,
        /** Warning */
        WARN,
        /** Error */
        ERROR,
        /** Fatal */
        FATAL,
    }

    /** Map of loggers keyed by class */
    protected static final Map<Class<?>, Logger> loggers = new ConcurrentHashMap<>();

    /** Factory for LoggerAdapter. Declared after {@code loggers}, because creating it can call {@link #getLogger}. */
    protected static final LoggerAdapterFactory factory = getLoggerAdapterFactory();

    /** Flag indicating initialization is complete. */
    private static volatile boolean initialized;

    /** Logger adapter. */
    private final LoggerAdapter log;

    /**
     * Returns a {@link Logger}.
     *
     * @param clazz
     *            Class to be used as the logger category. Must not be {@literal null}.
     * @return {@link Logger}
     */
    public static Logger getLogger(final Class<?> clazz) {
        assertArgumentNotNull("clazz", clazz);

        if (factory == null) {
            // the logging backend calls back while this class is still starting it
            return new Logger(new JulLoggerAdapter(clazz));
        }
        if (!initialized) {
            initialize();
        }
        final Logger logger = loggers.get(clazz);
        if (logger != null) {
            return logger;
        }
        // Not computeIfAbsent(): creating an adapter can start the logging backend, which may call this method again.
        final Logger created = new Logger(clazz);
        return Objects.requireNonNullElse(loggers.putIfAbsent(clazz, created), created);
    }

    /**
     * Returns a formatted message string.
     *
     * @param messageCode
     *            Message code. Must not be {@literal null} or empty string.
     * @param args
     *            Arguments
     * @return Formatted message string
     */
    public static LogMessage format(final String messageCode, final Object... args) {
        assertArgumentNotEmpty("messageCode", messageCode);

        final LogLevel level = toLogLevel(messageCode);
        return new LogMessage(level, MessageFormatter.getSimpleMessage(messageCode, args));
    }

    private static LogLevel toLogLevel(final String messageCode) {
        return switch (messageCode.charAt(0)) {
        case 'D' -> LogLevel.DEBUG;
        case 'I' -> LogLevel.INFO;
        case 'W' -> LogLevel.WARN;
        case 'E' -> LogLevel.ERROR;
        case 'F' -> LogLevel.FATAL;
        default -> throw new ClIllegalArgumentException("messageCode", "ECL0009", asArray("messageCode", "messageCode : " + messageCode));
        };
    }

    /**
     * Initializes the {@link Logger}.
     */
    protected static void initialize() {
        synchronized (Logger.class) {
            if (initialized) {
                return;
            }
            initialized = true;
        }
        // Registered outside the synchronized block, because DisposableUtil has its own lock.
        DisposableUtil.addFirst(() -> {
            initialized = false;
            loggers.clear();
            factory.releaseAll();
        });
    }

    /**
     * Returns the logger adapter factory.
     * <p>
     * The logging frameworks are tried in the following order:
     * </p>
     * <ol>
     * <li>SLF4J, if it is on the class path and has a provider</li>
     * <li>Commons Logging, if it is on the class path and does not write through SLF4J</li>
     * <li>java.util.logging</li>
     * </ol>
     *
     * @return the logger adapter factory
     */
    protected static LoggerAdapterFactory getLoggerAdapterFactory() {
        if (isClassAvailable("org.slf4j.LoggerFactory")) {
            try {
                if (Slf4jLoggerAdapterFactory.hasProvider()) {
                    return new Slf4jLoggerAdapterFactory();
                }
            } catch (final Throwable ignore) {
                // Fall through to next option
            }
        }

        if (isClassAvailable("org.apache.commons.logging.LogFactory")) {
            try {
                // Commons Logging 1.3 writes through SLF4J when it can, and SLF4J without a provider drops every message.
                if (!JclLoggerAdapterFactory.usesSlf4j()) {
                    return new JclLoggerAdapterFactory();
                }
            } catch (final Throwable ignore) {
                // Fall through to next option
            }
        }

        // Default to java.util.logging
        return new JulLoggerAdapterFactory();
    }

    /**
     * Checks if a class is available on the classpath.
     *
     * @param className the fully qualified class name
     * @return true if the class is available, false otherwise
     */
    private static boolean isClassAvailable(final String className) {
        try {
            Class.forName(className, false, Logger.class.getClassLoader());
            return true;
        } catch (final ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /**
     * Constructs an instance.
     *
     * @param clazz
     *            The class to be used as the logging category.
     */
    protected Logger(final Class<?> clazz) {
        log = factory.getLoggerAdapter(clazz);
    }

    private Logger(final LoggerAdapter adapter) {
        log = adapter;
    }

    /**
     * Checks if debug level is enabled.
     *
     * @return true if debug is enabled, false otherwise
     */
    public boolean isDebugEnabled() {
        return log.isDebugEnabled();
    }

    /**
     * Outputs DEBUG information.
     *
     * @param message
     *            Message
     * @param throwable
     *            Exception
     */
    public void debug(final Object message, final Throwable throwable) {
        if (isDebugEnabled()) {
            log.debug(toString(message), throwable);
        }
    }

    /**
     * Outputs DEBUG information.
     *
     * @param message
     *            Message
     */
    public void debug(final Object message) {
        if (isDebugEnabled()) {
            log.debug(toString(message));
        }
    }

    /**
     * Checks if info level is enabled.
     *
     * @return true if info is enabled, false otherwise
     */
    public boolean isInfoEnabled() {
        return log.isInfoEnabled();
    }

    /**
     * Outputs INFO information.
     *
     * @param message
     *            Message
     * @param throwable
     *            Exception
     */
    public void info(final Object message, final Throwable throwable) {
        if (isInfoEnabled()) {
            log.info(toString(message), throwable);
        }
    }

    /**
     * Outputs INFO information.
     *
     * @param message
     *            Message
     */
    public void info(final Object message) {
        if (isInfoEnabled()) {
            log.info(toString(message));
        }
    }

    /**
     * Outputs WARN information.
     *
     * @param message
     *            Message
     * @param throwable
     *            Exception
     */
    public void warn(final Object message, final Throwable throwable) {
        log.warn(toString(message), throwable);
    }

    /**
     * Outputs WARN information.
     *
     * @param message
     *            Message
     */
    public void warn(final Object message) {
        log.warn(toString(message));
    }

    /**
     * Outputs ERROR information.
     *
     * @param message
     *            Message
     * @param throwable
     *            Exception
     */
    public void error(final Object message, final Throwable throwable) {
        log.error(toString(message), throwable);
    }

    /**
     * Outputs ERROR information.
     *
     * @param message
     *            Message
     */
    public void error(final Object message) {
        log.error(toString(message));
    }

    /**
     * Outputs FATAL information.
     *
     * @param message
     *            Message
     * @param throwable
     *            Exception
     */
    public void fatal(final Object message, final Throwable throwable) {
        log.fatal(toString(message), throwable);
    }

    /**
     * Outputs FATAL information.
     *
     * @param message
     *            Message
     */
    public void fatal(final Object message) {
        log.fatal(toString(message));
    }

    /**
     * Outputs a log entry.
     *
     * @param throwable
     *            Exception. Must not be {@literal null}.
     */
    public void log(final Throwable throwable) {
        assertArgumentNotNull("throwable", throwable);

        error(throwable.getMessage(), throwable);
    }

    /**
     * Outputs a log entry.
     *
     * @param messageCode
     *            Message code. Must not be {@literal null} or empty string.
     * @param args
     *            Arguments
     */
    public void log(final String messageCode, final Object... args) {
        assertArgumentNotEmpty("messageCode", messageCode);

        // Build the message only when it is going to be written.
        if (isEnabledFor(toLogLevel(messageCode))) {
            log(format(messageCode, args));
        }
    }

    /**
     * Outputs a log entry.
     * <p>
     * The log message should be created using the {@link #format(String, Object...)} method.
     * It is convenient to use a static import for {@link #format(String, Object...)}.
     * </p>
     *
     * <pre>
     * import static org.codelibs.core.log.Logger.format;
     *
     * Logger logger = Logger.getLogger(Xxx.class);
     * logger.log(format("DXXX0000", arg1, arg2, arg3));
     * </pre>
     *
     * @param logMessage
     *            Log message. Must not be {@literal null}.
     */
    public void log(final LogMessage logMessage) {
        assertArgumentNotNull("logMessage", logMessage);

        log(logMessage, null);
    }

    /**
     * Outputs a log entry.
     * <p>
     * The log message should be created using the {@link #format(String, Object...)} method.
     * It is convenient to use a static import for {@link #format(String, Object...)}.
     * </p>
     *
     * <pre>
     * import static org.codelibs.core.log.Logger.format;
     *
     * Logger logger = Logger.getLogger(Xxx.class);
     * logger.log(format("DXXX0000", arg1, arg2, arg3), t);
     * </pre>
     *
     * @param logMessage
     *            Log message. Must not be {@literal null}.
     * @param throwable
     *            Exception
     */
    public void log(final LogMessage logMessage, final Throwable throwable) {
        assertArgumentNotNull("logMessage", logMessage);

        final LogLevel level = logMessage.getLevel();
        if (isEnabledFor(level)) {
            final String message = logMessage.getMessage();
            switch (level) {
            case DEBUG -> log.debug(message, throwable);
            case INFO -> log.info(message, throwable);
            case WARN -> log.warn(message, throwable);
            case ERROR -> log.error(message, throwable);
            case FATAL -> log.fatal(message, throwable);
            }
        }
    }

    /**
     * Returns {@literal true} if the specified log level is enabled.
     *
     * @param logLevel
     *            Log level
     * @return {@literal true} if the specified log level is enabled
     */
    protected boolean isEnabledFor(final LogLevel logLevel) {
        return switch (logLevel) {
        case DEBUG -> log.isDebugEnabled();
        case INFO -> log.isInfoEnabled();
        case WARN -> log.isWarnEnabled();
        case ERROR -> log.isErrorEnabled();
        case FATAL -> log.isFatalEnabled();
        };
    }

    /**
     * Returns the string representation of the message object.
     *
     * @param message
     *            Message object
     * @return String representation of the message object
     */
    protected static String toString(final Object message) {
        return String.valueOf(message);
    }

    /**
     * The message to be logged.
     *
     * @author koichik
     */
    public static class LogMessage {
        /** Log level */
        protected final LogLevel level;

        /** Log message */
        protected final String message;

        /**
         * Constructs an instance.
         *
         * @param level
         *            Log level. Must not be {@literal null}.
         * @param message
         *            Log message.
         */
        public LogMessage(final LogLevel level, final String message) {
            assertArgumentNotNull("level", level);

            this.level = level;
            this.message = message;
        }

        /**
         * Returns the log level.
         *
         * @return the log level
         */
        public LogLevel getLevel() {
            return level;
        }

        /**
         * Returns the message.
         *
         * @return the message
         */
        public String getMessage() {
            return message;
        }

    }

}
