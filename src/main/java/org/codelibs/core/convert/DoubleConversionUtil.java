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
 * Utility class for conversions related to {@link Double}.
 *
 * @author higa
 */
public abstract class DoubleConversionUtil {

    /**
     * Do not instantiate.
     */
    protected DoubleConversionUtil() {
    }

    /**
     * Converts to {@link Double}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Double}
     */
    public static Double toDouble(final Object o) {
        return toDouble(o, null);
    }

    /**
     * Converts to {@link Double}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link Double}
     */
    public static Double toDouble(final Object o, final String pattern) {
        return switch (o) {
        case null -> null;
        case Double v -> v;
        case Number n -> Double.valueOf(n.doubleValue());
        case String s -> toDouble(s);
        case java.util.Date d -> pattern != null ? Double.valueOf(new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(d))
                : Double.valueOf(d.getTime());
        case Boolean b -> b ? 1d : 0d;
        default -> toDouble(o.toString());
        };
    }

    private static Double toDouble(final String s) {
        if (StringUtil.isEmpty(s)) {
            return null;
        }
        return Double.valueOf(DecimalFormatUtil.normalize(s));
    }

    /**
     * Converts to {@literal double}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@literal double}
     */
    public static double toPrimitiveDouble(final Object o) {
        return toPrimitiveDouble(o, null);
    }

    /**
     * Converts to {@literal double}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@literal double}
     */
    public static double toPrimitiveDouble(final Object o, final String pattern) {
        final Double v = toDouble(o, pattern);
        return v != null ? v : 0;
    }

}
