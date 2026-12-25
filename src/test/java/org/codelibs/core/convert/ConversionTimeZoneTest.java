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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import org.codelibs.core.beans.util.BeanUtil;
import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * The results must not depend on the time zone of the JVM, except for the java.sql types which hold its date and time.
 */
public class ConversionTimeZoneTest {

    private static final String[] JVM_ZONES = { "Asia/Tokyo", "America/New_York", "UTC" };

    private TimeZone original;

    @Before
    public void setUp() {
        original = TimeZone.getDefault();
        TimeZoneUtil.setDefault(null);
    }

    @After
    public void tearDown() {
        TimeZone.setDefault(original);
        TimeZoneUtil.setDefault(null);
    }

    @Test
    public void testDateIsReadAsUtc() {
        final Date expected = Date.from(Instant.parse("2027-01-02T10:00:00Z"));
        for (final String zone : JVM_ZONES) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
            assertThat(TimestampConversionUtil.toDate("2027-01-02 10:00:00"), is(expected)); // JDBC escape
            assertThat(TimestampConversionUtil.toDate("1/2/27, 10:00 AM"), is(expected)); // locale format
            assertThat(TimestampConversionUtil.toDate("2027-01-02T10:00", "yyyy-MM-dd'T'HH:mm"), is(expected));
            assertThat(TimestampConversionUtil.toDate(LocalDateTime.of(2027, 1, 2, 10, 0)), is(expected));
            assertThat(DateConversionUtil.toDate(LocalDate.of(2027, 1, 2)), is(Date.from(Instant.parse("2027-01-02T00:00:00Z"))));
            assertThat(TimeConversionUtil.toDate(LocalTime.of(10, 0)), is(Date.from(Instant.parse("1970-01-01T10:00:00Z"))));
            final Calendar calendar = TimestampConversionUtil.toCalendar("2027-01-02 10:00:00");
            assertThat(calendar.getTimeZone().getRawOffset(), is(0));
            assertThat(calendar.get(Calendar.HOUR_OF_DAY), is(10));
            assertThat(StringConversionUtil.toString(expected, "yyyy-MM-dd HH:mm"), is("2027-01-02 10:00"));
            assertThat(LongConversionUtil.toLong(expected, "yyyyMMddHH"), is(2027010210L));
            assertThat(TemporalConversionUtil.toLocalDateTime(expected), is(LocalDateTime.of(2027, 1, 2, 10, 0)));
        }
    }

    @Test
    public void testSqlTypesKeepTheirDateAndTime() {
        for (final String zone : JVM_ZONES) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
            final java.sql.Date date = DateConversionUtil.toSqlDate("2027-01-02");
            assertThat(date.toString(), is("2027-01-02"));
            assertThat(DateConversionUtil.toSqlDate("1/2/27").toString(), is("2027-01-02"));
            assertThat(DateConversionUtil.toSqlDate(LocalDate.of(2027, 1, 2)).toString(), is("2027-01-02"));
            assertThat(StringConversionUtil.toString(date, "yyyy-MM-dd"), is("2027-01-02"));
            assertThat(TemporalConversionUtil.toLocalDate(date), is(LocalDate.of(2027, 1, 2)));
            assertThat(TimeConversionUtil.toSqlTime("10:00:00").toString(), is("10:00:00"));
            assertThat(TimeConversionUtil.toSqlTime(LocalTime.of(10, 0)).toString(), is("10:00:00"));
            assertThat(TimestampConversionUtil.toSqlTimestamp("2027-01-02 10:00:00").toString(), is("2027-01-02 10:00:00.0"));
            assertThat(TimestampConversionUtil.toSqlTimestamp(LocalDateTime.of(2027, 1, 2, 10, 0)).toString(), is("2027-01-02 10:00:00.0"));
        }
    }

    @Test
    public void testBeanCopyOfDates() {
        for (final String zone : JVM_ZONES) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
            final DateBean bean = BeanUtil.copyMapToNewBean(
                    Map.of("utilDate", "2027-01-02 10:00:00", "sqlDate", "2027-01-02", "time", "10:00:00", "timestamp", "2027-01-02"),
                    DateBean.class);
            assertThat(bean.utilDate.getClass() == Date.class, is(true));
            assertThat(bean.utilDate, is(Date.from(Instant.parse("2027-01-02T10:00:00Z"))));
            assertThat(bean.sqlDate.toString(), is("2027-01-02"));
            assertThat(bean.time.toString(), is("10:00:00"));
            assertThat(bean.timestamp.toString(), is("2027-01-02 00:00:00.0"));

            final StringBean copied = BeanUtil.copyBeanToNewBean(bean, StringBean.class);
            final DateBean again = BeanUtil.copyBeanToNewBean(copied, DateBean.class);
            assertThat(again.utilDate, is(bean.utilDate));
            assertThat(again.sqlDate, is(bean.sqlDate));
            assertThat(again.time, is(bean.time));
            assertThat(again.timestamp, is(bean.timestamp));
        }
    }

    @Test
    public void testDateConverterReadsSqlProperties() {
        for (final String zone : JVM_ZONES) {
            TimeZone.setDefault(TimeZone.getTimeZone(zone));
            final DateBean bean =
                    BeanUtil.copyMapToNewBean(Map.of("utilDate", "2027/01/02", "sqlDate", "2027/01/02", "timestamp", "2027/01/02"),
                            DateBean.class, op -> op.dateConverter("yyyy/MM/dd"));
            assertThat(bean.utilDate, is(Date.from(Instant.parse("2027-01-02T00:00:00Z"))));
            assertThat(bean.sqlDate.toString(), is("2027-01-02"));
            assertThat(bean.timestamp.toString(), is("2027-01-02 00:00:00.0"));
        }
    }

    @Test
    public void testSignInJdbcEscapeFormat() {
        assertThrows(ParseRuntimeException.class, () -> TimestampConversionUtil.toDate("2027-01-02 +5:00:00"));
    }

    @Test
    public void testDefaultTimeZoneCanBeChanged() {
        TimeZoneUtil.setDefault(() -> TimeZone.getTimeZone("Asia/Tokyo"));
        assertThat(TimestampConversionUtil.toDate("2027-01-02 10:00:00"), is(Date.from(Instant.parse("2027-01-02T01:00:00Z"))));
    }

    public static class DateBean {
        public Date utilDate;
        public java.sql.Date sqlDate;
        public java.sql.Time time;
        public java.sql.Timestamp timestamp;
    }

    public static class StringBean {
        public String utilDate;
        public String sqlDate;
        public String time;
        public String timestamp;
    }

}
