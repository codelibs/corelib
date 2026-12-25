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
package org.codelibs.core.misc;

import java.util.TimeZone;
import java.util.function.Supplier;

/**
 * Utility class for {@link TimeZone}.
 */
public abstract class TimeZoneUtil {

    /**
     * Do not instantiate.
     */
    protected TimeZoneUtil() {
    }

    private static volatile Supplier<TimeZone> defaultTimeZoneSupplier;

    /**
     * Returns the default time zone of this library. This is not {@link TimeZone#getDefault()}: it is UTC unless a supplier
     * set by {@link #setDefault(Supplier)} returns another time zone.
     * <p>
     * The conversion utilities use it for strings without an offset and for local {@code java.time} values. To use the time
     * zone of the JVM instead, call {@code TimeZoneUtil.setDefault(TimeZone::getDefault)}.
     * </p>
     *
     * @return the default time zone, never {@code null}
     */
    public static TimeZone getDefault() {
        final Supplier<TimeZone> supplier = defaultTimeZoneSupplier; // read once, it can be changed meanwhile
        final TimeZone timeZone = supplier == null ? null : supplier.get();
        return timeZone == null ? TimeZone.getTimeZone("UTC") : timeZone;
    }

    /**
     * Sets the default time zone supplier.
     *
     * @param timeZoneSupplier
     *            the supplier for the default time zone, or {@code null} to reset it to UTC
     */
    public static void setDefault(final Supplier<TimeZone> timeZoneSupplier) {
        defaultTimeZoneSupplier = timeZoneSupplier;
    }
}
