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
package org.codelibs.core.beans.converter;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 *
 */
public class DateConverterTest {

    @After
    public void resetTimeZone() {
        TimeZoneUtil.setDefault(null);
    }

    @Before
    public void useJvmTimeZone() {
        // the expected values of these tests are in the time zone of the JVM
        TimeZoneUtil.setDefault(TimeZone::getDefault);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetAsObjectAndGetAsString() throws Exception {
        final DateConverter converter = new DateConverter("yyyy/MM/dd");
        final Date result = (Date) converter.getAsObject("2008/01/16");
        assertThat(result.getTime(), is(java.sql.Date.valueOf("2008-01-16").getTime()));
        assertThat(converter.getAsString(result), is("2008/01/16"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIsTarget() throws Exception {
        final DateConverter converter = new DateConverter("yyyy/MM/dd");
        assertThat(converter.isTarget(Date.class), is(true));
        assertThat(converter.isTarget(Timestamp.class), is(not(true)));
    }

    /**
     * A pattern with text fields must be formatted with the locale that is used to parse it.
     */
    @Test
    public void testRoundTripOnOtherJvmLocale() {
        final Locale jvmLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.JAPAN);
            final DateConverter converter = new DateConverter("d MMM yyyy h:mm a");
            final Date value = new Date(Timestamp.valueOf("2020-01-02 12:04:00").getTime());
            assertThat(converter.getAsObject(converter.getAsString(value)), is((Object) value));
        } finally {
            Locale.setDefault(jvmLocale);
        }
    }

}
