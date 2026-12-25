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

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Locale;

import junit.framework.TestCase;

/**
 * @author shinsuke
 *
 */
public class StringConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    @SuppressWarnings("deprecation")
    public void testFromWindowsMapping() throws Exception {
        assertNull(StringConversionUtil.fromWindowsMapping(null));
        assertEquals("", StringConversionUtil.fromWindowsMapping(""));
        assertEquals("abc 123", StringConversionUtil.fromWindowsMapping("abc 123"));
        assertEquals("abc\uFF5E\u2225\uFF0D\uFFE0\uFFE1\uFFE2",
                StringConversionUtil.fromWindowsMapping("abc\u301C\u2016\u2212\u00A2\u00A3\u00AC"));
    }

    /**
     * @throws Exception
     */
    @SuppressWarnings("deprecation")
    public void testToWindowsMapping() throws Exception {
        assertNull(StringConversionUtil.toWindowsMapping(null));
        assertEquals("", StringConversionUtil.toWindowsMapping(""));
        assertEquals("abc 123", StringConversionUtil.toWindowsMapping("abc 123"));
        assertEquals("abc\u301C\u2016\u2212\u00A2\u00A3\u00AC",
                StringConversionUtil.toWindowsMapping("abc\uFF5E\u2225\uFF0D\uFFE0\uFFE1\uFFE2"));
    }

    public void testToWindows31JCharacters() throws Exception {
        assertNull(StringConversionUtil.toWindows31JCharacters(null));
        assertEquals("", StringConversionUtil.toWindows31JCharacters(""));
        assertEquals("abc\uFF5E\u2225\uFF0D\uFFE0\uFFE1\uFFE2",
                StringConversionUtil.toWindows31JCharacters("abc\u301C\u2016\u2212\u00A2\u00A3\u00AC"));
    }

    public void testToJisCharacters() throws Exception {
        assertNull(StringConversionUtil.toJisCharacters(null));
        assertEquals("", StringConversionUtil.toJisCharacters(""));
        assertEquals("abc\u301C\u2016\u2212\u00A2\u00A3\u00AC",
                StringConversionUtil.toJisCharacters("abc\uFF5E\u2225\uFF0D\uFFE0\uFFE1\uFFE2"));
    }

    public void testToString() throws Exception {
        final Date date = new Date(0L);
        assertNull(StringConversionUtil.toString((Object) null));
        assertNull(StringConversionUtil.toString((Number) null, "0"));
        assertNull(StringConversionUtil.toString((Date) null, "yyyy"));
        assertEquals("a", StringConversionUtil.toString("a"));
        assertEquals(date.toString(), StringConversionUtil.toString((Object) date));
        assertEquals("1970", StringConversionUtil.toString((Object) date, "yyyy"));
        assertEquals("1000.5", StringConversionUtil.toString((Object) new BigDecimal("1000.5")));
        assertEquals("1,000.50", StringConversionUtil.toString((Object) 1000.5, "#,##0.00"));
        assertEquals("AQI=", StringConversionUtil.toString(new byte[] { 1, 2 }));
        assertEquals("true", StringConversionUtil.toString(Boolean.TRUE));
    }

    /**
     * A Date written with a pattern of this library is parsed back on a JVM with another locale.
     *
     * @throws Exception
     */
    public void testDateRoundTripOnJapaneseJvm() throws Exception {
        final Locale original = Locale.getDefault();
        final Locale format = Locale.getDefault(Locale.Category.FORMAT);
        final Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.JAPAN);

            final Date date = java.sql.Date.valueOf("2020-01-02");
            final String datePattern = DateConversionUtil.getMediumPattern();
            final String dateString = StringConversionUtil.toString(date, datePattern);
            assertEquals(date.getTime(), DateConversionUtil.toSqlDate(dateString, datePattern).getTime());

            final Time time = Time.valueOf("13:34:56");
            final String timePattern = TimeConversionUtil.getMediumPattern();
            final String timeString = StringConversionUtil.toString(time, timePattern);
            assertEquals(time.getTime(), TimeConversionUtil.toSqlTime(timeString, timePattern).getTime());

            final Timestamp timestamp = Timestamp.valueOf("2020-01-02 12:04:05");
            final String timestampPattern = TimestampConversionUtil.getMediumPattern();
            final String timestampString = StringConversionUtil.toString(timestamp, timestampPattern);
            assertEquals(timestamp, TimestampConversionUtil.toSqlTimestamp(timestampString, timestampPattern));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, format);
            Locale.setDefault(Locale.Category.DISPLAY, display);
        }
    }

    public void testNumberRoundTripOnGermanJvm() throws Exception {
        final Locale original = Locale.getDefault();
        final Locale format = Locale.getDefault(Locale.Category.FORMAT);
        final Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.GERMANY);
            final String str = StringConversionUtil.toString(1234.5, "#,##0.0");
            assertEquals("1,234.5", str);
            assertEquals(Double.valueOf(1234.5), DoubleConversionUtil.toDouble(str));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, format);
            Locale.setDefault(Locale.Category.DISPLAY, display);
        }
    }
}
