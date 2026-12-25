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
package org.codelibs.core.convert;

import static org.codelibs.core.lang.StringUtil.isEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.sql.Timestamp;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.misc.TimeZoneUtil;

/**
 * Utility for converting objects to {@code java.time} types such as {@link LocalDate}, {@link LocalDateTime}, {@link LocalTime},
 * {@link Instant}, {@link OffsetDateTime}, and {@link ZonedDateTime}.
 * <p>
 * This complements {@link DateConversionUtil}, {@link TimeConversionUtil}, and {@link TimestampConversionUtil}, which convert to the legacy
 * {@link Date}, {@link Calendar}, and {@link java.sql.Timestamp} types.
 * </p>
 * <p>
 * The following source object types are supported:
 * </p>
 * <ul>
 * <li>The target {@code java.time} type itself (returned as-is).</li>
 * <li>{@link Instant}, {@link OffsetDateTime} and {@link ZonedDateTime}, treated as absolute points on the time line. An
 * {@link OffsetDateTime} converted to a {@link ZonedDateTime}, and the reverse, keeps its offset.</li>
 * <li>{@link LocalDateTime}, when converting to {@link LocalDate} or {@link LocalTime}.</li>
 * <li>{@link LocalDate}, when converting to {@link LocalDateTime} (the start of the day).</li>
 * <li>{@link Date} (including {@link java.sql.Timestamp}, {@link java.sql.Date}, and {@link java.sql.Time}), converted from its millisecond
 * value. {@link java.sql.Timestamp} additionally preserves nanosecond precision.</li>
 * <li>{@link Calendar}, converted from its instant.</li>
 * <li>{@link Number} (for example {@link Long}), interpreted as epoch milliseconds.</li>
 * <li>{@link String} in ISO-8601 format, parsed with the {@code parse} method of the target type (for example {@link LocalDate#parse}).</li>
 * </ul>
 * <p>
 * A {@literal null} source object is always converted to {@literal null}. Any other unsupported source object is converted from its
 * {@link Object#toString()} representation, and a {@link ParseRuntimeException} is thrown when it cannot be parsed.
 * </p>
 * <p>
 * Converting from an absolute point on the time line (a {@link Date}, {@link Calendar}, {@link Instant}, {@link OffsetDateTime},
 * {@link ZonedDateTime}, or epoch milliseconds) to a zone-dependent type requires a {@link ZoneId}. The overloads that do not take a
 * {@link ZoneId} use the default time zone of {@link TimeZoneUtil}, which is UTC unless changed, except for a {@code java.sql} value,
 * for which they use the JVM default time zone. The zone is not used when the source is a {@link String}, because ISO-8601 strings
 * already carry their own zone or offset information (or none at all).
 * </p>
 *
 * @author shinsuke
 * @see DateConversionUtil
 * @see TimeConversionUtil
 * @see TimestampConversionUtil
 */
public abstract class TemporalConversionUtil {

    /**
     * Do not instantiate.
     */
    protected TemporalConversionUtil() {
    }

    /**
     * Converts the given object to a {@link LocalDate} using the default time zone of {@link TimeZoneUtil}, which is UTC unless changed.
     * A {@code java.sql} value keeps its own date and time, which are those of the JVM time zone.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link LocalDate}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalDate toLocalDate(final Object src) {
        return toLocalDate(src, defaultZone(src));
    }

    /**
     * Converts the given object to a {@link LocalDate}.
     *
     * @param src
     *            The source object to convert.
     * @param zoneId
     *            The time zone used when the source is an absolute point on the time line. Must not be {@literal null}.
     * @return The converted {@link LocalDate}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalDate toLocalDate(final Object src, final ZoneId zoneId) {
        assertArgumentNotNull("zoneId", zoneId);
        if (src == null) {
            return null;
        }
        if (src instanceof LocalDate) {
            return (LocalDate) src;
        }
        // its own calendar differs from the one of java.time before 1582
        if (src instanceof final java.sql.Date date && zoneId.equals(ZoneId.systemDefault())) {
            return date.toLocalDate();
        }
        if (src instanceof final LocalDateTime dateTime) {
            return dateTime.toLocalDate();
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return instant.atZone(zoneId).toLocalDate();
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return LocalDate.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Converts the given object to a {@link LocalDateTime} using the default time zone of {@link TimeZoneUtil}, which is UTC unless changed.
     * A {@code java.sql} value keeps its own date and time, which are those of the JVM time zone.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link LocalDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalDateTime toLocalDateTime(final Object src) {
        return toLocalDateTime(src, defaultZone(src));
    }

    /**
     * Converts the given object to a {@link LocalDateTime}.
     *
     * @param src
     *            The source object to convert.
     * @param zoneId
     *            The time zone used when the source is an absolute point on the time line. Must not be {@literal null}.
     * @return The converted {@link LocalDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalDateTime toLocalDateTime(final Object src, final ZoneId zoneId) {
        assertArgumentNotNull("zoneId", zoneId);
        if (src == null) {
            return null;
        }
        if (src instanceof LocalDateTime) {
            return (LocalDateTime) src;
        }
        if (src instanceof final LocalDate date) {
            return date.atStartOfDay();
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return LocalDateTime.ofInstant(instant, zoneId);
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return LocalDateTime.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Converts the given object to a {@link LocalTime} using the default time zone of {@link TimeZoneUtil}, which is UTC unless changed.
     * A {@code java.sql} value keeps its own date and time, which are those of the JVM time zone.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link LocalTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalTime toLocalTime(final Object src) {
        return toLocalTime(src, defaultZone(src));
    }

    /**
     * Converts the given object to a {@link LocalTime}.
     *
     * @param src
     *            The source object to convert.
     * @param zoneId
     *            The time zone used when the source is an absolute point on the time line. Must not be {@literal null}.
     * @return The converted {@link LocalTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static LocalTime toLocalTime(final Object src, final ZoneId zoneId) {
        assertArgumentNotNull("zoneId", zoneId);
        if (src == null) {
            return null;
        }
        if (src instanceof LocalTime) {
            return (LocalTime) src;
        }
        if (src instanceof final LocalDateTime dateTime) {
            return dateTime.toLocalTime();
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return instant.atZone(zoneId).toLocalTime();
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return LocalTime.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Converts the given object to an {@link Instant}.
     * <p>
     * An {@link Instant} is an absolute point on the time line, so no time zone is required.
     * </p>
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link Instant}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static Instant toInstant(final Object src) {
        if (src == null) {
            return null;
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return instant;
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return Instant.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Converts the given object to an {@link OffsetDateTime} using the default time zone of {@link TimeZoneUtil}, which is UTC unless changed.
     * A {@code java.sql} value keeps its own date and time, which are those of the JVM time zone.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link OffsetDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static OffsetDateTime toOffsetDateTime(final Object src) {
        return toOffsetDateTime(src, defaultZone(src));
    }

    /**
     * Converts the given object to an {@link OffsetDateTime}.
     *
     * @param src
     *            The source object to convert.
     * @param zoneId
     *            The time zone used when the source is an absolute point on the time line. Must not be {@literal null}.
     * @return The converted {@link OffsetDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static OffsetDateTime toOffsetDateTime(final Object src, final ZoneId zoneId) {
        assertArgumentNotNull("zoneId", zoneId);
        if (src == null) {
            return null;
        }
        if (src instanceof OffsetDateTime) {
            return (OffsetDateTime) src;
        }
        if (src instanceof final ZonedDateTime dateTime) {
            return dateTime.toOffsetDateTime();
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return OffsetDateTime.ofInstant(instant, zoneId);
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return OffsetDateTime.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Converts the given object to a {@link ZonedDateTime} using the default time zone of {@link TimeZoneUtil}, which is UTC unless changed.
     * A {@code java.sql} value keeps its own date and time, which are those of the JVM time zone.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link ZonedDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static ZonedDateTime toZonedDateTime(final Object src) {
        return toZonedDateTime(src, defaultZone(src));
    }

    /**
     * Converts the given object to a {@link ZonedDateTime}.
     *
     * @param src
     *            The source object to convert.
     * @param zoneId
     *            The time zone used when the source is an absolute point on the time line. Must not be {@literal null}.
     * @return The converted {@link ZonedDateTime}, or {@literal null} if the source is {@literal null} or an empty string.
     */
    public static ZonedDateTime toZonedDateTime(final Object src, final ZoneId zoneId) {
        assertArgumentNotNull("zoneId", zoneId);
        if (src == null) {
            return null;
        }
        if (src instanceof ZonedDateTime) {
            return (ZonedDateTime) src;
        }
        if (src instanceof final OffsetDateTime dateTime) {
            return dateTime.toZonedDateTime();
        }
        final Instant instant = toEpochInstant(src);
        if (instant != null) {
            return ZonedDateTime.ofInstant(instant, zoneId);
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        try {
            return ZonedDateTime.parse(str);
        } catch (final DateTimeParseException e) {
            throw parseFailure(str, e);
        }
    }

    /**
     * Returns the {@link Instant} for a source object that represents an absolute point on the time line.
     * <p>
     * Handles {@link Instant}, {@link OffsetDateTime}, {@link ZonedDateTime}, {@link Timestamp} (preserving nanosecond precision),
     * {@link Date} (via its millisecond value, which is safe for {@link java.sql.Date} and {@link java.sql.Time} whose {@code toInstant}
     * is unsupported), {@link Calendar}, and {@link Number} (interpreted as epoch milliseconds). Returns {@literal null} for any other
     * type, including {@link String}, so the caller can fall back to string parsing.
     * </p>
     *
     * @param src
     *            The source object. Must not be {@literal null}.
     * @return The corresponding {@link Instant}, or {@literal null} if the source does not represent an absolute point on the time line.
     */
    protected static Instant toEpochInstant(final Object src) {
        if (src instanceof Instant) {
            return (Instant) src;
        }
        if (src instanceof final OffsetDateTime dateTime) {
            return dateTime.toInstant();
        }
        if (src instanceof final ZonedDateTime dateTime) {
            return dateTime.toInstant();
        }
        if (src instanceof Timestamp) {
            return ((Timestamp) src).toInstant();
        }
        if (src instanceof Date) {
            return Instant.ofEpochMilli(((Date) src).getTime());
        }
        if (src instanceof Calendar) {
            return ((Calendar) src).toInstant();
        }
        if (src instanceof Number) {
            return Instant.ofEpochMilli(((Number) src).longValue());
        }
        return null;
    }

    /**
     * Returns the instant of a {@code java.time} source of the legacy date converters, or {@literal null} for any other type. Local types
     * are taken to be in the given time zone.
     *
     * @param src
     *            The source object.
     * @param timeZone
     *            The time zone of local types.
     * @return The instant, or {@literal null} if the source is not a {@code java.time} value with a date.
     */
    static Instant toInstantOfJavaTime(final Object src, final TimeZone timeZone) {
        try {
            final Instant instant = switch (src) {
            case Instant value -> value;
            case OffsetDateTime dateTime -> dateTime.toInstant();
            case ZonedDateTime dateTime -> dateTime.toInstant();
            case LocalDateTime dateTime -> toInstantOfLocal(dateTime, timeZone);
            case LocalDate date -> toInstantOfLocal(date.atStartOfDay(), timeZone);
            default -> null;
            };
            if (instant != null) {
                instant.toEpochMilli(); // fails for a value that no legacy date can hold
            }
            return instant;
        } catch (final ArithmeticException e) {
            final ParseRuntimeException failure = new ParseRuntimeException(src.toString());
            failure.initCause(e);
            throw failure;
        }
    }

    // The calendar of the legacy classes differs from the one of java.time before 1582, and old time zone offsets differ as well.
    static Instant toInstantOfLocal(final LocalDateTime dateTime, final TimeZone timeZone) {
        dateTime.toInstant(ZoneOffset.UTC).toEpochMilli(); // the calendar would overflow silently
        final Calendar calendar = new GregorianCalendar(timeZone, Locale.ROOT);
        calendar.clear();
        calendar.set(dateTime.getYear(), dateTime.getMonthValue() - 1, dateTime.getDayOfMonth(), dateTime.getHour(), dateTime.getMinute(),
                dateTime.getSecond());
        return Instant.ofEpochMilli(calendar.getTimeInMillis()).plusNanos(dateTime.getNano());
    }

    // A java.sql value holds the date and time of the JVM time zone, so it is read and written in that zone.
    static TimeZone timeZoneOf(final Object value) {
        if (value instanceof java.sql.Date || value instanceof java.sql.Time || value instanceof Timestamp) {
            return TimeZone.getDefault();
        }
        return TimeZoneUtil.getDefault();
    }

    private static ZoneId defaultZone(final Object src) {
        return timeZoneOf(src).toZoneId();
    }

    // formats a date in the time zone that its type calls for, and in the locale of LocaleUtil
    static String format(final Date date, final String pattern) {
        final SimpleDateFormat format = new SimpleDateFormat(pattern, LocaleUtil.getDefault());
        format.setTimeZone(timeZoneOf(date));
        return format.format(date);
    }

    // Reads the fields of a string in the JDBC escape format, which the caller has checked, in the given time zone. A value
    // out of range rolls over, as in valueOf of the JDBC classes.
    static Date parseFields(final String str, final String pattern, final TimeZone timeZone) {
        final SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.ROOT);
        format.setTimeZone(timeZone);
        return format.parse(str, new ParsePosition(0));
    }

    private static ParseRuntimeException parseFailure(final String str, final DateTimeParseException cause) {
        final ParseRuntimeException e = new ParseRuntimeException(str);
        e.initCause(cause);
        return e;
    }

}
