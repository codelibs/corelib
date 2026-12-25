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

import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.misc.TimeZoneUtil;

/**
 * Utility class for conversions related to {@link Calendar}.
 *
 * @author higa
 */
public abstract class CalendarConversionUtil {

    /**
     * Do not instantiate.
     */
    protected CalendarConversionUtil() {
    }

    /**
     * Converts to {@link Calendar}.
     * <p>
     * A string may be a date and time or a date only. The source is converted as by
     * {@link TimestampConversionUtil#toCalendar(Object)}, and, if that fails, as by {@link DateConversionUtil#toCalendar(Object)}, so the
     * calendar uses the locale of {@link org.codelibs.core.misc.LocaleUtil#getDefault()}.
     * </p>
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Calendar}
     */
    public static Calendar toCalendar(final Object o) {
        return toCalendar(o, null);
    }

    /**
     * Converts to {@link Calendar}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link Calendar}
     */
    public static Calendar toCalendar(final Object o, final String pattern) {
        try {
            return TimestampConversionUtil.toCalendar(o, pattern);
        } catch (final ParseRuntimeException e) {
            return DateConversionUtil.toCalendar(o, pattern);
        }
    }

    /**
     * Converts to a {@link Calendar} with the default time zone of {@link TimeZoneUtil} (UTC unless changed) and the default locale of
     * {@link LocaleUtil}.
     *
     * @param calendar
     *            {@link Calendar}
     * @return The converted {@link Calendar}
     */
    public static Calendar localize(final Calendar calendar) {
        assertArgumentNotNull("calendar", calendar);
        final Calendar localCalendar = Calendar.getInstance(TimeZoneUtil.getDefault(), LocaleUtil.getDefault());
        localCalendar.setTimeInMillis(calendar.getTimeInMillis());
        return localCalendar;
    }

}
