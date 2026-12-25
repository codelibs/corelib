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
import java.text.SimpleDateFormat;

import org.codelibs.core.lang.StringUtil;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.text.DecimalFormatUtil;

/**
 * Utility class for conversions related to {@link BigDecimal}.
 *
 * @author higa
 */
public abstract class BigDecimalConversionUtil {

    /**
     * Do not instantiate.
     */
    protected BigDecimalConversionUtil() {
    }

    /**
     * Converts to {@link BigDecimal}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@link BigDecimal}
     */
    public static BigDecimal toBigDecimal(final Object o) {
        return toBigDecimal(o, null);
    }

    /**
     * Converts to {@link BigDecimal}.
     *
     * @param o
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@link BigDecimal}
     */
    public static BigDecimal toBigDecimal(final Object o, final String pattern) {
        return switch (o) {
        case null -> null;
        case BigDecimal dec -> dec;
        case java.util.Date d -> new BigDecimal(
                pattern != null ? new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(d) : Long.toString(d.getTime()));
        case Boolean b -> b ? BigDecimal.ONE : BigDecimal.ZERO;
        case String s -> StringUtil.isEmpty(s) ? null : normalize(parse(s));
        default -> normalize(new BigDecimal(o.toString()));
        };
    }

    // The plain form (as BigDecimal.toString() writes it) comes first: the locale's grouping separator may be '.'.
    private static BigDecimal parse(final String s) {
        try {
            return new BigDecimal(s);
        } catch (final NumberFormatException e) {
            return new BigDecimal(DecimalFormatUtil.normalize(s));
        }
    }

    /**
     * Converts a {@link BigDecimal} to a string.
     *
     * @param dec
     *            The {@link BigDecimal} to convert
     * @return The converted string
     */
    public static String toString(final BigDecimal dec) {
        return dec.toPlainString();
    }

    /**
     * Normalizes a {@link BigDecimal}.
     *
     * @param dec
     *            The {@link BigDecimal} to normalize
     * @return The normalized data
     */
    private static BigDecimal normalize(final BigDecimal dec) {
        // same as parsing dec.toPlainString() again, whose cost grows quadratically with the exponent
        return dec.scale() < 0 ? dec.setScale(0) : dec;
    }

}
