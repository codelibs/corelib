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
 * Utility class for conversions related to {@link Float}.
 *
 * @author higa
 */
public abstract class FloatConversionUtil {

    /**
     * Do not instantiate.
     */
    protected FloatConversionUtil() {
    }

    /**
     * Converts to {@link Float}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Float}
     */
    public static Float toFloat(final Object o) {
        return toFloat(o, null);
    }

    /**
     * Converts to {@link Float}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link Float}
     */
    public static Float toFloat(final Object o, final String pattern) {
        return switch (o) {
        case null -> null;
        case Float v -> v;
        case Number n -> Float.valueOf(n.floatValue());
        case String s -> toFloat(s);
        case java.util.Date d -> pattern != null ? Float.valueOf(new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(d))
                : Float.valueOf(d.getTime());
        case Boolean b -> b ? 1f : 0f;
        default -> toFloat(o.toString());
        };
    }

    private static Float toFloat(final String s) {
        if (StringUtil.isEmpty(s)) {
            return null;
        }
        return Float.valueOf(DecimalFormatUtil.normalize(s));
    }

    /**
     * Converts to {@literal float}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@literal float}
     */
    public static float toPrimitiveFloat(final Object o) {
        return toPrimitiveFloat(o, null);
    }

    /**
     * Converts to {@literal float}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@literal float}
     */
    public static float toPrimitiveFloat(final Object o, final String pattern) {
        final Float v = toFloat(o, pattern);
        return v != null ? v : 0;
    }

}
