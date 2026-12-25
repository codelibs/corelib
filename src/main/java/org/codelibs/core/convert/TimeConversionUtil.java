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

import static java.text.DateFormat.FULL;
import static java.text.DateFormat.LONG;
import static java.text.DateFormat.MEDIUM;
import static java.text.DateFormat.SHORT;
import static java.text.DateFormat.getTimeInstance;
import static org.codelibs.core.lang.StringUtil.isEmpty;
import static org.codelibs.core.lang.StringUtil.isNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.sql.Time;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.TimeZone;

import org.codelibs.core.collection.MultiIterator;
import org.codelibs.core.exception.ClUnsupportedOperationException;
import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.misc.TimeZoneUtil;

/**
 * Utility for converting time-representing objects to {@link Date}, {@link Calendar}, or {@link Time}.
 * <p>
 * For objects representing only dates, see {@link DateConversionUtil}. For objects representing both date and time,
 * refer to {@link TimestampConversionUtil}.
 * </p>
 * <p>
 * If the source object is an instance of {@link Date}, {@link Calendar}, or {@link Time},
 * the conversion uses their millisecond value to create the target object.
 * An {@link java.time.Instant}, {@link java.time.OffsetDateTime} or {@link java.time.ZonedDateTime} is converted from its instant, and a
 * {@link java.time.LocalDateTime} or {@link java.time.LocalDate} (at the start of the day) is taken to be in the time zone of the conversion (see below).
 * A {@link java.time.LocalTime} is taken as that time on 1970-01-01, without the fraction of a second, as {@link Time#valueOf(java.time.LocalTime)}
 * does.
 * For other types, the conversion uses the string representation of the source object.
 * </p>
 * <p>
 * A pattern given by the caller is parsed leniently: for example, {@literal 25:00} with {@literal HH:mm} becomes 01:00 of the next day.
 * The locale dependent formats described below are parsed strictly, so a time that does not exist is rejected.
 * In the JDBC escape format, a value that is out of range moves to the next day or month, as in the {@code valueOf} method of
 * {@code Time}.
 * </p>
 * <p>
 * A string without an offset, and a local {@code java.time} value, is taken to be in {@link TimeZoneUtil#getDefault()}, which is UTC unless
 * changed. The JVM default time zone is used only for {@code java.sql} results, which hold the date and time of that zone. The default
 * locale is {@link LocaleUtil#getDefault()}, which is English unless changed.
 * </p>
 * <p>
 * If no pattern is specified, the pattern used for conversion depends on the locale as follows.
 * The patterns come from the locale data (CLDR) of the running JDK; the examples are those of Java 21.
 * </p>
 * <table border="1">
 * <caption>Conversion Patterns</caption>
 * <tr>
 * <th>Category</th>
 * <th>Pattern</th>
 * <th>Example for {@link Locale#ENGLISH}</th>
 * </tr>
 * <tr>
 * <td rowspan="4">Standard {@link DateFormat} formats</td>
 * <td>{@link DateFormat#SHORT} format</td>
 * <td>{@literal h:mm a}</td>
 * </tr>
 * <tr>
 * <td>{@link DateFormat#MEDIUM} format</td>
 * <td>{@literal h:mm:ss a}</td>
 * </tr>
 * <tr>
 * <td>{@link DateFormat#LONG} format</td>
 * <td>{@literal h:mm:ss a z}</td>
 * </tr>
 * <tr>
 * <td>{@link DateFormat#FULL} format</td>
 * <td>{@literal h:mm:ss a zzzz}</td>
 * </tr>
 * <tr>
 * <td rowspan="2">Plain formats (the formats of {@link DateFormat} without delimiters)</td>
 * <td>{@link DateFormat#SHORT} format without delimiters</td>
 * <td>{@literal hmma}</td>
 * </tr>
 * <tr>
 * <td>{@link DateFormat#MEDIUM} format without delimiters</td>
 * <td>{@literal hmmssa}</td>
 * </tr>
 * <tr>
 * <td>Other</td>
 * <td>{@link Time#valueOf(String) JDBC escape syntax} format</td>
 * <td>{@literal HH:mm:ss}</td>
 * </tr>
 * </table>
 *
 * @author koichik
 * @see DateConversionUtil
 * @see TimestampConversionUtil
 */
public abstract class TimeConversionUtil {

    /**
     * Do not instantiate.
     */
    protected TimeConversionUtil() {
    }

    /** Array of styles held by {@link DateFormat} */
    protected static final int[] STYLES = new int[] { SHORT, MEDIUM, LONG, FULL };

    /**
     * Returns the pattern string for {@link DateFormat#SHORT} style in the default locale.
     *
     * @return the pattern string for {@link DateFormat#SHORT} style
     */
    public static String getShortPattern() {
        return getShortPattern(LocaleUtil.getDefault());
    }

    /**
     * Returns the pattern string for {@link DateFormat#SHORT} style in the specified locale.
     *
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return the pattern string for {@link DateFormat#SHORT} style
     */
    public static String getShortPattern(final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return ((SimpleDateFormat) getTimeInstance(SHORT, locale)).toPattern();
    }

    /**
     * Returns the pattern string for {@link DateFormat#MEDIUM} style in the default locale.
     *
     * @return the pattern string for {@link DateFormat#MEDIUM} style
     */
    public static String getMediumPattern() {
        return getMediumPattern(LocaleUtil.getDefault());
    }

    /**
     * Returns the pattern string for {@link DateFormat#MEDIUM} style in the specified locale.
     *
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return the pattern string for {@link DateFormat#MEDIUM} style
     */
    public static String getMediumPattern(final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return ((SimpleDateFormat) getTimeInstance(MEDIUM, locale)).toPattern();
    }

    /**
     * Returns the pattern string for {@link DateFormat#LONG} style in the default locale.
     *
     * @return the pattern string for {@link DateFormat#LONG} style
     */
    public static String getLongPattern() {
        return getLongPattern(LocaleUtil.getDefault());
    }

    /**
     * Returns the pattern string for {@link DateFormat#LONG} style in the specified locale.
     *
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return the pattern string for {@link DateFormat#LONG} style
     */
    public static String getLongPattern(final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return ((SimpleDateFormat) getTimeInstance(LONG, locale)).toPattern();
    }

    /**
     * Returns the pattern string for {@link DateFormat#FULL} style in the default locale.
     *
     * @return the pattern string for {@link DateFormat#FULL} style
     */
    public static String getFullPattern() {
        return getFullPattern(LocaleUtil.getDefault());
    }

    /**
     * Returns the pattern string for {@link DateFormat#FULL} style in the specified locale.
     *
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return the pattern string for {@link DateFormat#FULL} style
     */
    public static String getFullPattern(final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return ((SimpleDateFormat) getTimeInstance(FULL, locale)).toPattern();
    }

    /**
     * Converts the given object to a {@link Date}.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link Date}.
     */
    public static Date toDate(final Object src) {
        return toDate(src, null, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Date}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @return The converted {@link Date}.
     */
    public static Date toDate(final Object src, final String pattern) {
        return toDate(src, pattern, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Date}.
     *
     * @param src
     *            The source object to convert.
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return The converted {@link Date}.
     */
    public static Date toDate(final Object src, final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return toDate(src, null, locale);
    }

    /**
     * Converts the given object to a {@link Date}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @param locale
     *            Locale.
     * @return The converted {@link Date}.
     */
    protected static Date toDate(final Object src, final String pattern, final Locale locale) {
        if (src == null) {
            return null;
        }
        if (src.getClass() == Date.class) {
            return (Date) src;
        }
        if (src instanceof Date) {
            return new Date(((Date) src).getTime());
        }
        if (src instanceof Calendar) {
            return new Date(((Calendar) src).getTimeInMillis());
        }
        final TimeZone timeZone = TimeZoneUtil.getDefault();
        final Instant instant = toInstant(src, timeZone);
        if (instant != null) {
            return Date.from(instant);
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        Date date = parse(str, pattern, locale, timeZone);
        if (date == null) {
            date = parseJdbcEscape(str, timeZone);
        }
        if (date != null) {
            return date;
        }
        throw new ParseRuntimeException(str);
    }

    /**
     * Converts the given object to a {@link Calendar}.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link Calendar}.
     */
    public static Calendar toCalendar(final Object src) {
        return toCalendar(src, null, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Calendar}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @return The converted {@link Calendar}.
     */
    public static Calendar toCalendar(final Object src, final String pattern) {
        return toCalendar(src, pattern, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Calendar}.
     *
     * @param src
     *            The source object to convert.
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return The converted {@link Calendar}.
     */
    public static Calendar toCalendar(final Object src, final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return toCalendar(src, null, locale);
    }

    /**
     * Converts the given object to a {@link Calendar}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @param locale
     *            Locale.
     * @return The converted {@link Calendar}.
     */
    protected static Calendar toCalendar(final Object src, final String pattern, final Locale locale) {
        if (src == null) {
            return null;
        }
        if (src instanceof Calendar) {
            return (Calendar) src;
        }
        if (src instanceof Date) {
            return toCalendar((Date) src, locale);
        }
        final TimeZone timeZone = TimeZoneUtil.getDefault();
        final Instant instant = toInstant(src, timeZone);
        if (instant != null) {
            return toCalendar(Date.from(instant), locale);
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        Date date = parse(str, pattern, locale, timeZone);
        if (date == null) {
            date = parseJdbcEscape(str, timeZone);
        }
        if (date != null) {
            return toCalendar(date, locale);
        }
        throw new ParseRuntimeException(str);
    }

    /**
     * Converts the given object to a {@link Time}.
     *
     * @param src
     *            The source object to convert.
     * @return The converted {@link Time}.
     */
    public static Time toSqlTime(final Object src) {
        return toSqlTime(src, null, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Time}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @return The converted {@link Time}.
     */
    public static Time toSqlTime(final Object src, final String pattern) {
        return toSqlTime(src, pattern, LocaleUtil.getDefault());
    }

    /**
     * Converts the given object to a {@link Time}.
     *
     * @param src
     *            The source object to convert.
     * @param locale
     *            Locale. Must not be {@literal null}.
     * @return The converted {@link Time}.
     */
    public static Time toSqlTime(final Object src, final Locale locale) {
        assertArgumentNotNull("locale", locale);
        return toSqlTime(src, null, locale);
    }

    /**
     * Converts the given object to a {@link Time}.
     *
     * @param src
     *            The source object to convert.
     * @param pattern
     *            The pattern string.
     * @param locale
     *            Locale.
     * @return The converted {@link Time}.
     */
    protected static Time toSqlTime(final Object src, final String pattern, final Locale locale) {
        if (src == null) {
            return null;
        }
        if (src.getClass() == Time.class) {
            return (Time) src;
        }
        if (src instanceof Date) {
            return new Time(((Date) src).getTime());
        }
        if (src instanceof Calendar) {
            return new Time(((Calendar) src).getTimeInMillis());
        }
        // a java.sql value holds the date and time of the JVM time zone
        final TimeZone timeZone = TimeZone.getDefault();
        final Instant instant = toInstant(src, timeZone);
        if (instant != null) {
            return new Time(instant.toEpochMilli());
        }
        final String str = src.toString();
        if (isEmpty(str)) {
            return null;
        }
        final Date date = parse(str, pattern, locale, timeZone);
        if (date != null) {
            return new Time(date.getTime());
        }
        final Time value = toSqlTimeJdbcEscape(str);
        if (value != null) {
            return value;
        }
        throw new ParseRuntimeException(str);
    }

    /**
     * Converts a string to a {@link Date}.
     *
     * @param str
     *            The string to convert.
     * @param locale
     *            The locale.
     * @return The converted {@link Date}.
     */
    @SuppressWarnings("unchecked")
    protected static Date toDate(final String str, final Locale locale) {
        return parse(str, null, locale, TimeZoneUtil.getDefault());
    }

    /**
     * Converts a string to a {@link Date}.
     *
     * @param str
     *            The string to convert.
     * @param format
     *            {@link DateFormat}
     * @return The converted {@link Date}
     */
    protected static Date toDate(final String str, final DateFormat format) {
        return DateConversionUtil.toDate(str, format);
    }

    /**
     * Converts a {@link Date} to a {@link Calendar}.
     *
     * @param date
     *            {@link Date}
     * @param locale
     *            Locale
     * @return The converted {@link Calendar}
     */
    protected static Calendar toCalendar(final Date date, final Locale locale) {
        final TimeZone timeZone = TemporalConversionUtil.timeZoneOf(date);
        final Calendar calendar = locale == null ? Calendar.getInstance(timeZone) : Calendar.getInstance(timeZone, locale);
        calendar.setTime(date);
        return calendar;
    }

    /**
     * Converts a string to a {@link Time}.
     *
     * @param str
     *            The string to convert.
     * @return The converted {@link Time}.
     */
    protected static Time toSqlTimeJdbcEscape(final String str) {
        try {
            return Time.valueOf(str);
        } catch (final IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * Converts a pattern string to a plain pattern string without delimiters.
     *
     * @param pattern
     *            The pattern string.
     * @return The plain pattern string without delimiters.
     */
    protected static String toPlainPattern(final String pattern) {
        final StringBuilder buf = new StringBuilder(pattern.length());
        for (int i = 0; i < pattern.length(); ++i) {
            final char ch = pattern.charAt(i);
            if (Character.isLetterOrDigit(ch) || Character.isWhitespace(ch)) {
                buf.append(ch);
            }
        }
        if (buf.indexOf("HH") == -1) {
            final int pos = buf.indexOf("H");
            if (pos != -1) {
                buf.replace(pos, pos + 1, "HH");
            }
        }
        if (buf.indexOf("mm") == -1) {
            final int pos = buf.indexOf("m");
            if (pos != -1) {
                buf.replace(pos, pos + 1, "mm");
            }
        }
        if (buf.indexOf("ss") == -1) {
            final int pos = buf.indexOf("s");
            if (pos != -1) {
                buf.replace(pos, pos + 1, "ss");
            }
        }
        return new String(buf);
    }

    // the pattern, then the formats of the locale, in the given time zone; null if none of them reads the whole string
    private static Date parse(final String str, final String pattern, final Locale locale, final TimeZone timeZone) {
        if (isNotEmpty(pattern)) {
            final SimpleDateFormat format = new SimpleDateFormat(pattern, locale);
            format.setTimeZone(timeZone);
            final Date date = toDate(str, format);
            if (date != null) {
                return date;
            }
        }
        for (final DateFormat format : MultiIterator.iterable(new DateFormatIterator(locale), new PlainDateFormatIterator(str, locale))) {
            if (format == null) {
                continue;
            }
            format.setTimeZone(timeZone);
            final Date date = toDate(str, format);
            if (date != null) {
                return date;
            }
        }
        return null;
    }

    // the fields of the JDBC escape format in the given time zone
    private static Date parseJdbcEscape(final String str, final TimeZone timeZone) {
        return toSqlTimeJdbcEscape(str) == null ? null : TemporalConversionUtil.parseFields(str, "HH:mm:ss", timeZone);
    }

    /**
     * An {@link Iterator} that iterates over {@link DateFormat} instances corresponding to the styles supported by the locale.
     *
     * @author koichik
     */
    protected static class DateFormatIterator implements Iterator<DateFormat> {

        /** Locale */
        protected final Locale locale;

        /** Index indicating the current style */
        protected int index;

        /**
         * Constructs an instance.
         *
         * @param locale
         *            Locale
         */
        public DateFormatIterator(final Locale locale) {
            this.locale = locale;
        }

        @Override
        public boolean hasNext() {
            return index < STYLES.length;
        }

        @Override
        public DateFormat next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            final int style = STYLES[index++];
            final DateFormat format = DateFormat.getTimeInstance(style, locale);
            format.setLenient(false);
            return format;
        }

        @Override
        public void remove() {
            throw new ClUnsupportedOperationException("remove");
        }

    }

    /**
     * An {@link Iterator} that iterates over {@link DateFormat} instances corresponding to the styles supported by the locale.
     *
     * @author koichik
     */
    protected static class PlainDateFormatIterator implements Iterator<DateFormat> {

        /** Source string to convert */
        protected final String src;

        /** Locale */
        protected final Locale locale;

        /** Index indicating the current style */
        protected int index;

        /**
         * Constructs an instance.
         *
         * @param src
         *            The string to convert.
         * @param locale
         *            Locale.
         */
        public PlainDateFormatIterator(final String src, final Locale locale) {
            this.src = src;
            this.locale = locale;
        }

        @Override
        public boolean hasNext() {
            return index < STYLES.length;
        }

        @Override
        public DateFormat next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            final int style = STYLES[index++];
            final DateFormat format = DateFormat.getTimeInstance(style, locale);
            if (format instanceof final SimpleDateFormat simpleFormat) {
                return DateConversionUtil.newPlainDateFormat(toPlainPattern(simpleFormat.toPattern()), src, locale);
            }
            return null;
        }

        @Override
        public void remove() {
            throw new ClUnsupportedOperationException("remove");
        }

    }

    private static Instant toInstant(final Object src, final TimeZone timeZone) {
        if (src instanceof final LocalTime time) {
            return TemporalConversionUtil.toInstantOfLocal(time.withNano(0).atDate(LocalDate.EPOCH), timeZone);
        }
        return TemporalConversionUtil.toInstantOfJavaTime(src, timeZone);
    }

}
