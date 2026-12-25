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

import java.text.SimpleDateFormat;

import org.codelibs.core.lang.StringUtil;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.text.DecimalFormatUtil;

/**
 * Utility class for conversions related to {@link Short}.
 *
 * @author higa
 */
public abstract class ShortConversionUtil {

    /**
     * Do not instantiate.
     */
    protected ShortConversionUtil() {
    }

    /**
     * Converts to {@link Short}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Short}
     */
    public static Short toShort(final Object o) {
        return toShort(o, null);
    }

    /**
     * Converts to {@link Short}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link Short}
     * @throws NumberFormatException
     *             if the source is not a number, or its integral part is out of range
     */
    public static Short toShort(final Object o, final String pattern) {
        return switch (o) {
        case null -> null;
        case Short v -> v;
        case Number n -> narrow(n);
        case String s -> toShort(s);
        case java.util.Date d -> pattern != null ? Short.valueOf(new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(d))
                : narrow(d.getTime());
        case Boolean b -> b ? (short) 1 : (short) 0;
        default -> toShort(o.toString());
        };
    }

    private static Short toShort(final String s) {
        if (StringUtil.isEmpty(s)) {
            return null;
        }
        return Short.valueOf(DecimalFormatUtil.normalize(s));
    }

    private static short narrow(final Number n) {
        return (short) NumberConversionUtil.toLongInRange(n, Short.MIN_VALUE, Short.MAX_VALUE);
    }

    /**
     * Converts to {@literal short}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@literal short}
     */
    public static short toPrimitiveShort(final Object o) {
        return toPrimitiveShort(o, null);
    }

    /**
     * Converts to {@literal short}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@literal short}
     * @throws NumberFormatException
     *             if the source is not a number, or its integral part is out of range
     */
    public static short toPrimitiveShort(final Object o, final String pattern) {
        final Short v = toShort(o, pattern);
        return v != null ? v : (short) 0;
    }

}
