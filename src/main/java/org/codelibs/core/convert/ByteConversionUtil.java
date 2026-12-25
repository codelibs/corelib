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
 * Utility class for conversions related to {@link Byte}.
 *
 * @author higa
 */
public abstract class ByteConversionUtil {

    /**
     * Do not instantiate.
     */
    protected ByteConversionUtil() {
    }

    /**
     * Converts to {@link Byte}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Byte}
     */
    public static Byte toByte(final Object o) {
        return toByte(o, null);
    }

    /**
     * Converts to {@link Byte}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link Byte}
     * @throws NumberFormatException
     *             if the source is not a number, or its integral part is out of range
     */
    public static Byte toByte(final Object o, final String pattern) {
        return switch (o) {
        case null -> null;
        case Byte v -> v;
        case Number n -> narrow(n);
        case String s -> toByte(s);
        case java.util.Date d -> pattern != null ? Byte.valueOf(new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(d))
                : narrow(d.getTime());
        case Boolean b -> b ? (byte) 1 : (byte) 0;
        default -> toByte(o.toString());
        };
    }

    private static Byte toByte(final String s) {
        if (StringUtil.isEmpty(s)) {
            return null;
        }
        return Byte.valueOf(DecimalFormatUtil.normalize(s));
    }

    private static byte narrow(final Number n) {
        return (byte) NumberConversionUtil.toLongInRange(n, Byte.MIN_VALUE, Byte.MAX_VALUE);
    }

    /**
     * Converts to {@literal byte}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@literal byte}
     */
    public static byte toPrimitiveByte(final Object o) {
        return toPrimitiveByte(o, null);
    }

    /**
     * Converts to {@literal byte}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@literal byte}
     * @throws NumberFormatException
     *             if the source is not a number, or its integral part is out of range
     */
    public static byte toPrimitiveByte(final Object o, final String pattern) {
        final Byte v = toByte(o, pattern);
        return v != null ? v : (byte) 0;
    }

}
