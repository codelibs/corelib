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

import static org.codelibs.core.convert.TimestampConversionUtil.getLongPattern;
import static org.codelibs.core.convert.TimestampConversionUtil.toCalendar;
import static org.codelibs.core.convert.TimestampConversionUtil.toDate;
import static org.codelibs.core.convert.TimestampConversionUtil.toPlainPattern;
import static org.codelibs.core.convert.TimestampConversionUtil.toSqlTimestamp;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.codelibs.core.exception.NullArgumentException;
import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 */
public class TimestampConversionUtilTest {

    @Before
    public void setUp() throws Exception {
        // the expected values of these tests are in the time zone of the JVM
        TimeZoneUtil.setDefault(TimeZone::getDefault);
        LocaleUtil.setDefault(() -> Locale.JAPANESE);
    }

    @After
    public void tearDown() throws Exception {
        TimeZoneUtil.setDefault(null);
        LocaleUtil.setDefault(null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_Null() throws Exception {
        assertThat(toDate((Object) null, Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_EmptyString() throws Exception {
        assertThat(toDate((Object) "", Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_ShortStyle() throws Exception {
        final Date date = toDate((Object) "10/9/7 11:49", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(date), is("2010/09/07 11:49:00"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_MediumStyle() throws Exception {
        final Date date = toDate((Object) "2010/9/7 11:49:10", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_LongStyle() throws Exception {
        final Date date = toDate((Object) "2010年9月7日 11:49:10 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_FullStyle() throws Exception {
        final Date date = toDate((Object) "2010年9月7日火曜日 11時49分10秒 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_PlainFormat() throws Exception {
        final Date date = toDate((Object) "20100907 114910", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_JdbcEscapeFormat() throws Exception {
        final Date date = toDate((Object) "2010-09-07 11:49:10.123", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss.SSS", Locale.ROOT).format(date), is("2010/09/07 11:49:10.123"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_SpecificLocale() throws Exception {
        final Date date = toDate((Object) "Sep 7, 2010, 11:49:10 AM", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_SpecificPattern() throws Exception {
        final Date date = toDate("07/09/10 10:49:11", "dd/MM/yy ss:mm:HH", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(date), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_Null() throws Exception {
        assertThat(toCalendar((Object) null, Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_EmptyString() throws Exception {
        assertThat(toCalendar("", Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_ShortStyle() throws Exception {
        final Calendar calendar = toCalendar("10/9/7 11:49", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:00"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_MediumStyle() throws Exception {
        final Calendar calendar = toCalendar("2010/9/7 11:49:10", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_LongStyle() throws Exception {
        final Calendar calendar = toCalendar("2010年9月7日 11:49:10 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_FullStyle() throws Exception {
        final Calendar calendar = toCalendar("2010年9月7日火曜日 11時49分10秒 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_PlainFormat() throws Exception {
        final Calendar calendar = toCalendar("20100907 114910", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_JdbcEscapeFormat() throws Exception {
        final Calendar calendar = toCalendar("2010-09-07 11:49:10.123", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss.SSS", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10.123"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_SpecificLocale() throws Exception {
        final Calendar calendar = toCalendar("Sep 7, 2010, 11:49:10 AM", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_SpecificPattern() throws Exception {
        final Calendar calendar = toCalendar("07/09/10 10:49:11", "dd/MM/yy ss:mm:HH", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * The locale passed to {@code toCalendar} must be honored when parsing the pattern.
     * The default locale is {@link Locale#JAPANESE} (see {@link #setUp()}), so the English
     * month name only parses when the explicitly supplied {@link Locale#US} is used.
     *
     * @throws Exception
     */
    @Test
    public void testToCalendar_SpecificPatternWithLocale() throws Exception {
        final Calendar calendar = toCalendar("Sep 7, 2010 11:49:10", "MMM d, yyyy HH:mm:ss", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(calendar.getTime()), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlTimestamp_Null() throws Exception {
        assertThat(toSqlTimestamp(null, Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_EmptyString() throws Exception {
        assertThat(toSqlTimestamp("", Locale.JAPAN), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_ShortStyle() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("10/9/7 11:49", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:00"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_MediumStyle() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("2010/9/7 11:49:10", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_LongStyle() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("2010年9月7日 11:49:10 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_FullStyle() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("2010年9月7日火曜日 11時49分10秒 JST", Locale.JAPAN);
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        df.setTimeZone(TimeZone.getTimeZone("JST"));
        assertThat(df.format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_PlainFormat() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("20100907 114910", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_JdbcEscapeFormat() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("2010-09-07 11:49:10.123", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss.SSS", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:10.123"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_SpecificLocale() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("Sep 7, 2010, 11:49:10 AM", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToTimestamp_SpecificPattern() throws Exception {
        final Timestamp timestamp = toSqlTimestamp("07/09/10 10:49:11", "dd/MM/yy ss:mm:HH", Locale.JAPAN);
        assertThat(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT).format(timestamp), is("2010/09/07 11:49:10"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToPlainPattern() throws Exception {
        assertThat(toPlainPattern("y/M/d H:m:s"), is("yyMMdd HHmmss"));
    }

    /**
     * {@code getLongPattern} must reject a {@code null} locale, consistent with the other
     * {@code getXxxPattern(Locale)} methods.
     *
     * @throws Exception
     */
    @Test(expected = NullArgumentException.class)
    public void testGetLongPattern_NullLocale() throws Exception {
        getLongPattern(null);
    }

    /**
     * A date or time that does not exist is rejected instead of rolling over into another one.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_ImpossibleDateTime() throws Exception {
        assertThrows(ParseRuntimeException.class, () -> toDate((Object) "9/7/2010 11:49", Locale.JAPAN));
        assertThrows(ParseRuntimeException.class, () -> toSqlTimestamp((Object) "13/1/10, 1:00 AM", Locale.ENGLISH));
        assertThrows(ParseRuntimeException.class, () -> toCalendar((Object) "2010/02/30 11:49:10", Locale.JAPAN));
    }

    /**
     * The English pattern has a narrow no-break space before AM/PM. Typed text has an ordinary space.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_AsciiSpaceBeforeAmPm() throws Exception {
        final SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ROOT);
        assertThat(df.format(toDate((Object) "9/7/10, 11:49 AM", Locale.US)), is("2010/09/07 11:49:00"));
        assertThat(df.format(toDate((Object) "9/7/10, 11:49\u202FAM", Locale.US)), is("2010/09/07 11:49:00"));
        assertThat(df.format(toSqlTimestamp((Object) "Sep 7, 2010, 11:49:10 PM", Locale.US)), is("2010/09/07 23:49:10"));
    }

    /**
     * Literal text in the pattern of a locale makes the plain pattern invalid. It must not prevent the JDBC format.
     *
     * @throws Exception
     */
    @Test
    public void testToTimestamp_LocaleWithLiteralInPattern() throws Exception {
        final Timestamp timestamp = toSqlTimestamp((Object) "2010-09-07 11:49:10.12", Locale.of("pt", "BR"));
        assertThat(timestamp, is(Timestamp.valueOf("2010-09-07 11:49:10.12")));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_JavaTime() throws Exception {
        final Instant instant = Instant.parse("2010-09-07T06:05:04.123456789Z");
        final Date expected = new Date(instant.toEpochMilli());
        assertThat(toDate(instant), is(expected));
        assertThat(toDate(OffsetDateTime.ofInstant(instant, ZoneOffset.ofHours(5))), is(expected));
        assertThat(toDate(instant.atZone(ZoneId.of("Asia/Tokyo"))), is(expected));
        assertThat(toDate(LocalDateTime.ofInstant(instant, ZoneId.systemDefault())), is(expected));
        assertThat(toDate(LocalDate.of(2010, 9, 7)), is(new Date(java.sql.Date.valueOf("2010-09-07").getTime())));
        assertThat(toCalendar(instant).getTimeInMillis(), is(instant.toEpochMilli()));
        // a Timestamp keeps the nanoseconds
        assertThat(toSqlTimestamp(instant), is(Timestamp.from(instant)));
    }

    /**
     * A value of the JDBC escape format that is out of range rolls over, as in {@link java.sql.Timestamp#valueOf(String)}.
     */
    @Test
    public void testToTimestamp_JdbcEscapeFormatRollsOver() {
        for (final String value : new String[] { "2027-02-30 10:00:00", "2027-01-02 24:00:00", " 2027-01-02 10:00:00.123456789 " }) {
            assertThat(TimestampConversionUtil.toSqlTimestamp(value), is(java.sql.Timestamp.valueOf(value)));
            assertThat(TimestampConversionUtil.toDate(value).getTime(), is(java.sql.Timestamp.valueOf(value).getTime()));
        }
    }
}
