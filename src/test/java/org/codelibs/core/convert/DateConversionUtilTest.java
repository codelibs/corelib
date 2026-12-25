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

import static org.codelibs.core.TestUtil.sameClass;
import static org.codelibs.core.convert.DateConversionUtil.toCalendar;
import static org.codelibs.core.convert.DateConversionUtil.toDate;
import static org.codelibs.core.convert.DateConversionUtil.toPlainPattern;
import static org.codelibs.core.convert.DateConversionUtil.toSqlDate;
import static org.codelibs.core.convert.DateConversionUtil.toSqlDateJdbcEscape;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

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

import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 */
public class DateConversionUtilTest {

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
        assertThat(toDate(null), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_EmptyString() throws Exception {
        assertThat(toDate(""), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_ShortStyle() throws Exception {
        final Date date = toDate("10/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_MediumStyle() throws Exception {
        final Date date = toDate("2010/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_LongStyle() throws Exception {
        final Date date = toDate("2010/09/07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_FullStyle() throws Exception {
        final Date date = toDate("2010年9月7日");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_PlainFormat() throws Exception {
        final Date date = toDate("20100907");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_JdbcEscapeFormat() throws Exception {
        final Date date = toDate("2010-09-07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
        // not a java.sql.Date, whose toInstant() is unsupported
        assertThat(date.getClass(), is(sameClass(Date.class)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_SpecificLocale() throws Exception {
        final Date date = toDate((Object) "SEP 7, 2010", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_SpecificPattern() throws Exception {
        final Date date = toDate("07//09//10", "dd//MM//yy");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_Null() throws Exception {
        assertThat(toCalendar(null), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_EmptyString() throws Exception {
        assertThat(toCalendar(""), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_ShortStyle() throws Exception {
        final Calendar calendar = toCalendar("10/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_MediumStyle() throws Exception {
        final Calendar calendar = toCalendar("2010/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_LongStyle() throws Exception {
        final Calendar calendar = toCalendar("2010/09/07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_FullStyle() throws Exception {
        final Calendar calendar = toCalendar("2010年9月7日");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_PlainFormat() throws Exception {
        final Calendar calendar = toCalendar("20100907");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_JdbcEscapeFormat() throws Exception {
        final Calendar calendar = toCalendar("2010-09-07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_SpecificLocale() throws Exception {
        final Calendar calendar = toCalendar("SEP 7, 2010", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_SpecificPattern() throws Exception {
        final Calendar calendar = toCalendar("07//09//10", "dd//MM//yy");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(calendar.getTime()), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDateJdbcEscape_Null() throws Exception {
        assertThat(toSqlDateJdbcEscape(null), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDateJdbcEscape_EmptyString() throws Exception {
        assertThat(toSqlDateJdbcEscape(""), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_ShortStyle() throws Exception {
        final java.sql.Date date = toSqlDate("10/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_MediumStyle() throws Exception {
        final java.sql.Date date = toSqlDate("2010/9/7");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_LongStyle() throws Exception {
        final java.sql.Date date = toSqlDate("2010/09/07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_FullStyle() throws Exception {
        final java.sql.Date date = toSqlDate("2010年9月7日");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_PlainFormat() throws Exception {
        final java.sql.Date date = toSqlDate("20100907");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_JdbcEscapeFormat() throws Exception {
        final java.sql.Date date = toSqlDate("2010-09-07");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_SpecificLocale() throws Exception {
        final java.sql.Date date = toSqlDate("SEP 7, 2010", Locale.US);
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_SpecificPattern() throws Exception {
        final java.sql.Date date = toSqlDate("07//09//10", "dd//MM//yy");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToPlainPattern() throws Exception {
        assertThat(toPlainPattern("y/M/d"), is("yyMMdd"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToSqlDate_NullObject() throws Exception {
        assertThat(toSqlDate(null), is(nullValue()));
        assertThat(toSqlDate(""), is(nullValue()));
    }

    /**
     * A date that does not exist is rejected instead of rolling over into another date.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_ImpossibleDate() throws Exception {
        LocaleUtil.setDefault(() -> Locale.ENGLISH);
        for (final String str : new String[] { "2010/09/07", "13/45/10", "2/30/10" }) {
            assertThrows(str, ParseRuntimeException.class, () -> toDate(str));
            assertThrows(str, ParseRuntimeException.class, () -> toDate(str, "yyyy-MM-dd"));
            assertThrows(str, ParseRuntimeException.class, () -> toCalendar(str));
            assertThrows(str, ParseRuntimeException.class, () -> toSqlDate(str));
        }
        assertThrows(ParseRuntimeException.class, () -> toDate((Object) "2010/02/30", Locale.JAPANESE));
    }

    /**
     * A pattern given by the caller stays lenient.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_SpecificPatternIsLenient() throws Exception {
        final Date date = toDate("2027-02-30", "yyyy-MM-dd");
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2027/03/02"));
    }

    /**
     * A day-first pattern must not read a year-first string with a four digit year.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_PlainFormatDayFirstLocale() throws Exception {
        assertThrows(ParseRuntimeException.class, () -> toDate((Object) "20100907", Locale.GERMANY));
        final Date date = toDate((Object) "070910", Locale.GERMANY);
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * The plain formats use the given locale, not the one of the JVM.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_PlainFormatUsesGivenLocale() throws Exception {
        final Locale original = Locale.getDefault();
        final Locale format = Locale.getDefault(Locale.Category.FORMAT);
        final Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.of("th", "TH"));
            final Date date = toDate((Object) "100907", Locale.JAPANESE);
            assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, format);
            Locale.setDefault(Locale.Category.DISPLAY, display);
        }
    }

    /**
     * Literal text in the pattern of a locale makes the plain pattern invalid. It must not break the conversion.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_LocaleWithLiteralInPattern() throws Exception {
        assertThrows(ParseRuntimeException.class, () -> toDate((Object) "x".repeat(15), Locale.of("pt", "BR")));
    }

    /**
     * Where the pattern of a locale has a narrow no-break space, an ordinary space is accepted too.
     *
     * @throws Exception
     */
    @Test
    public void testToDate_AsciiSpaceForNoBreakSpace() throws Exception {
        final Date date = toDate((Object) "7 \u0441\u0435\u043d\u0442\u044f\u0431\u0440\u044f 2010 \u0433.", Locale.of("ru"));
        assertThat(new SimpleDateFormat("yyyy/MM/dd", Locale.ROOT).format(date), is("2010/09/07"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToDate_JavaTime() throws Exception {
        final Instant instant = Instant.parse("2010-09-07T06:05:04Z");
        final Date expected = Date.from(instant);
        assertThat(toDate(instant), is(expected));
        assertThat(toDate(OffsetDateTime.ofInstant(instant, ZoneOffset.ofHours(5))), is(expected));
        assertThat(toDate(instant.atZone(ZoneId.of("Asia/Tokyo"))), is(expected));
        assertThat(toDate(LocalDateTime.ofInstant(instant, ZoneId.systemDefault())), is(expected));
        assertThat(toDate(LocalDate.of(2010, 9, 7)), is(new Date(java.sql.Date.valueOf("2010-09-07").getTime())));
        assertThat(toCalendar(instant).getTimeInMillis(), is(instant.toEpochMilli()));
        assertThat(toSqlDate(instant).getTime(), is(instant.toEpochMilli()));
    }

    /**
     * A date in a plain format of the locale that does not exist is rejected, not rolled over.
     */
    @Test
    public void testToDate_PlainFormatIsStrict() {
        assertThrows(ParseRuntimeException.class, () -> toDate("270230"));
        assertThrows(ParseRuntimeException.class, () -> toDate("20270230"));
    }

    /**
     * A local date keeps its fields, also before 1582 and before the time zones were standardized.
     */
    @Test
    public void testLegacyDatesKeepLocalFields() {
        for (final String date : new String[] { "0001-01-01", "1500-01-01", "1880-01-01", "2020-01-02" }) {
            final java.sql.Date expected = java.sql.Date.valueOf(date);
            assertThat(toSqlDate(LocalDate.parse(date)), is(expected));
            assertThat(TemporalConversionUtil.toLocalDate(expected), is(LocalDate.parse(date)));
        }
    }

    /**
     * A value that no legacy date can hold is rejected.
     */
    @Test
    public void testToDate_OutOfRange() {
        assertThrows(ParseRuntimeException.class, () -> toDate(LocalDate.MAX));
        assertThrows(ParseRuntimeException.class, () -> toSqlDate(LocalDate.MAX));
        assertThrows(ParseRuntimeException.class, () -> toDate(Instant.MAX));
        assertThrows(ParseRuntimeException.class, () -> TimestampConversionUtil.toSqlTimestamp(LocalDateTime.MAX));
    }

    /**
     * A value of the JDBC escape format that is out of range rolls over, as in {@link java.sql.Date#valueOf(String)}.
     */
    @Test
    public void testToDate_JdbcEscapeFormatRollsOver() {
        assertThat(toSqlDate("2027-02-30"), is(java.sql.Date.valueOf("2027-03-02")));
        assertThat(toDate("2027-02-30"), is(toDate("2027-03-02")));
        assertThrows(ParseRuntimeException.class, () -> toDate("2027-13-01")); // not the format at all
    }
}
