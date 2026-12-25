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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.sql.Timestamp;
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
 *
 */
public class CalendarConversionUtilTest {

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        // the expected values of these tests are in the time zone of the JVM
        TimeZoneUtil.setDefault(TimeZone::getDefault);
        TimeZone.setDefault(TimeZone.getTimeZone("GMT"));
    }

    /**
     * @throws Exception
     */
    @After
    public void tearDown() throws Exception {
        TimeZoneUtil.setDefault(null);
        TimeZone.setDefault(null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar() throws Exception {
        final Date date = new Date();
        final Calendar cal = CalendarConversionUtil.toCalendar(date);
        assertEquals(date, cal.getTime());
    }

    /**
     *
     * @throws Exception
     */
    @Test
    public void testLocalize() throws Exception {
        final Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("JST"));
        final Calendar local = CalendarConversionUtil.localize(calendar);
        assertEquals(TimeZone.getDefault(), local.getTimeZone());
        assertEquals(calendar.getTimeInMillis(), local.getTimeInMillis());
    }

    /**
     * Test method for
     * {@link org.codelibs.core.convert.CalendarConversionUtil#localize(Calendar)}
     * .
     */
    @Test
    public void testCreateAndCopySrcNull() {
        final NullArgumentException e = assertThrows(NullArgumentException.class, () -> CalendarConversionUtil.localize(null));
        assertThat(e.getMessage(), is("[ECL0008]argument[calendar] is null."));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToCalendar_String() throws Exception {
        assertEquals(Timestamp.valueOf("2010-09-07 11:49:10").getTime(),
                CalendarConversionUtil.toCalendar("2010-09-07 11:49:10").getTimeInMillis());
        assertEquals(java.sql.Date.valueOf("2010-09-07").getTime(), CalendarConversionUtil.toCalendar("2010-09-07").getTimeInMillis());
        assertEquals(java.sql.Date.valueOf("2010-09-07").getTime(),
                CalendarConversionUtil.toCalendar("2010/09/07", "yyyy/MM/dd").getTimeInMillis());
        assertThrows(ParseRuntimeException.class, () -> CalendarConversionUtil.toCalendar("invalid"));
    }

    /**
     * The calendar uses the locale of LocaleUtil, as the date converters do.
     *
     * @throws Exception
     */
    @Test
    public void testToCalendar_Locale() throws Exception {
        try {
            LocaleUtil.setDefault(() -> Locale.FRANCE);
            assertEquals(Calendar.MONDAY, CalendarConversionUtil.toCalendar(new Date()).getFirstDayOfWeek());
            LocaleUtil.setDefault(() -> Locale.US);
            assertEquals(Calendar.SUNDAY, CalendarConversionUtil.toCalendar(new Date()).getFirstDayOfWeek());
        } finally {
            LocaleUtil.setDefault(null);
        }
    }
}
