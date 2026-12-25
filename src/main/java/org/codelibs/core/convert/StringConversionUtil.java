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

import static org.codelibs.core.lang.StringUtil.isEmpty;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import org.codelibs.core.misc.Base64Util;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.text.DecimalFormatSymbolsUtil;

/**
 * Utility class for conversions related to {@link String}.
 *
 * @author higa
 */
public abstract class StringConversionUtil {

    /**
     * Do not instantiate.
     */
    protected StringConversionUtil() {
    }

    /** WAVE DASH */
    public static final char WAVE_DASH = '\u301C';

    /** FULLWIDTH TILDE */
    public static final char FULLWIDTH_TILDE = '\uFF5E';

    /** DOUBLE VERTICAL LINE */
    public static final char DOUBLE_VERTICAL_LINE = '\u2016';

    /** PARALLEL TO */
    public static final char PARALLEL_TO = '\u2225';

    /** MINUS SIGN */
    public static final char MINUS_SIGN = '\u2212';

    /** FULLWIDTH HYPHEN-MINUS */
    public static final char FULLWIDTH_HYPHEN_MINUS = '\uFF0D';

    /** CENT SIGN */
    public static final char CENT_SIGN = '\u00A2';

    /** FULLWIDTH CENT SIGN */
    public static final char FULLWIDTH_CENT_SIGN = '\uFFE0';

    /** POUND SIGN */
    public static final char POUND_SIGN = '\u00A3';

    /** FULLWIDTH POUND SIGN */
    public static final char FULLWIDTH_POUND_SIGN = '\uFFE1';

    /** NOT SIGN */
    public static final char NOT_SIGN = '\u00AC';

    /** FULLWIDTH NOT SIGN */
    public static final char FULLWIDTH_NOT_SIGN = '\uFFE2';

    /**
     * Converts the given object to a string.
     *
     * @param value
     *            The object to convert
     * @return The converted {@literal String}
     */
    public static String toString(final Object value) {
        return toString(value, null);
    }

    /**
     * Converts the given object to a string.
     * <p>
     * A {@literal byte} array is written as Base64; use {@link Base64Util#decode(String)} to get the bytes back
     * ({@link BinaryConversionUtil#toBinary(Object)} returns the UTF-8 bytes of the string instead).
     * </p>
     *
     * @param value
     *            The object to convert
     * @param pattern
     *            The pattern string
     * @return The converted {@literal String}
     */
    public static String toString(final Object value, final String pattern) {
        return switch (value) {
        case null -> null;
        case String s -> s;
        case java.util.Date d -> toString(d, pattern);
        case Number n -> toString(n, pattern);
        case byte[] bytes -> Base64Util.encode(bytes);
        default -> value.toString();
        };
    }

    /**
     * Converts the given object to a string.
     *
     * @param value
     *            The object to convert
     * @param pattern
     *            The {@link DecimalFormat} pattern, applied with the symbols of {@link LocaleUtil#getDefault()}
     * @return The converted {@literal String}
     */
    public static String toString(final Number value, final String pattern) {
        if (value != null) {
            if (pattern != null) {
                return new DecimalFormat(pattern, DecimalFormatSymbolsUtil.getDecimalFormatSymbols()).format(value);
            }
            return value.toString();
        }
        return null;
    }

    /**
     * Converts the given object to a string.
     *
     * @param value
     *            The object to convert
     * @param pattern
     *            The {@link SimpleDateFormat} pattern, applied with {@link LocaleUtil#getDefault()}, the locale the date converters parse
     *            with
     * @return The converted {@literal String}
     */
    public static String toString(final java.util.Date value, final String pattern) {
        if (value != null) {
            if (pattern != null) {
                return new SimpleDateFormat(pattern, LocaleUtil.getDefault()).format(value);
            }
            return value.toString();
        }
        return null;
    }

    /**
     * Replaces the characters that the JIS mapping of Shift_JIS produces with the ones that the Windows mapping (Windows-31J) produces.
     * <p>
     * The name does not say the direction: this method changes text decoded with the JIS rules to the Windows characters. It does the same
     * as {@link #toWindows31JCharacters(String)}.
     * </p>
     *
     * @param source
     *            The string
     * @return The string with the Windows characters
     * @deprecated Use {@link #toWindows31JCharacters(String)}.
     */
    @Deprecated(since = "0.8.0", forRemoval = false)
    public static String fromWindowsMapping(final String source) {
        return toWindows31JCharacters(source);
    }

    /**
     * Replaces the characters that the Windows mapping (Windows-31J) of Shift_JIS produces with the ones that the JIS mapping produces.
     * <p>
     * The name does not say the direction: this method changes text decoded with the Windows rules to the JIS characters. It does the same
     * as {@link #toJisCharacters(String)}.
     * </p>
     *
     * @param source
     *            The string
     * @return The string with the JIS characters
     * @deprecated Use {@link #toJisCharacters(String)}.
     */
    @Deprecated(since = "0.8.0", forRemoval = false)
    public static String toWindowsMapping(final String source) {
        return toJisCharacters(source);
    }

    /**
     * Replaces the characters of the JIS mapping with those of the Windows mapping (Windows-31J):
     * {@link #WAVE_DASH} with {@link #FULLWIDTH_TILDE}, {@link #DOUBLE_VERTICAL_LINE} with {@link #PARALLEL_TO},
     * {@link #MINUS_SIGN} with {@link #FULLWIDTH_HYPHEN_MINUS}, {@link #CENT_SIGN} with {@link #FULLWIDTH_CENT_SIGN},
     * {@link #POUND_SIGN} with {@link #FULLWIDTH_POUND_SIGN} and {@link #NOT_SIGN} with {@link #FULLWIDTH_NOT_SIGN}.
     *
     * @param source
     *            The string
     * @return The replaced string, or {@code source} if it is {@literal null} or empty
     */
    public static String toWindows31JCharacters(final String source) {
        if (isEmpty(source)) {
            return source;
        }
        final char[] array = source.toCharArray();
        for (int i = 0; i < array.length; ++i) {
            array[i] = switch (array[i]) {
            case WAVE_DASH -> FULLWIDTH_TILDE;
            case DOUBLE_VERTICAL_LINE -> PARALLEL_TO;
            case MINUS_SIGN -> FULLWIDTH_HYPHEN_MINUS;
            case CENT_SIGN -> FULLWIDTH_CENT_SIGN;
            case POUND_SIGN -> FULLWIDTH_POUND_SIGN;
            case NOT_SIGN -> FULLWIDTH_NOT_SIGN;
            default -> array[i];
            };
        }
        return new String(array);
    }

    /**
     * Replaces the characters of the Windows mapping (Windows-31J) with those of the JIS mapping:
     * {@link #FULLWIDTH_TILDE} with {@link #WAVE_DASH}, {@link #PARALLEL_TO} with {@link #DOUBLE_VERTICAL_LINE},
     * {@link #FULLWIDTH_HYPHEN_MINUS} with {@link #MINUS_SIGN}, {@link #FULLWIDTH_CENT_SIGN} with {@link #CENT_SIGN},
     * {@link #FULLWIDTH_POUND_SIGN} with {@link #POUND_SIGN} and {@link #FULLWIDTH_NOT_SIGN} with {@link #NOT_SIGN}.
     *
     * @param source
     *            The string
     * @return The replaced string, or {@code source} if it is {@literal null} or empty
     */
    public static String toJisCharacters(final String source) {
        if (isEmpty(source)) {
            return source;
        }
        final char[] array = source.toCharArray();
        for (int i = 0; i < array.length; ++i) {
            array[i] = switch (array[i]) {
            case FULLWIDTH_TILDE -> WAVE_DASH;
            case PARALLEL_TO -> DOUBLE_VERTICAL_LINE;
            case FULLWIDTH_HYPHEN_MINUS -> MINUS_SIGN;
            case FULLWIDTH_CENT_SIGN -> CENT_SIGN;
            case FULLWIDTH_POUND_SIGN -> POUND_SIGN;
            case FULLWIDTH_NOT_SIGN -> NOT_SIGN;
            default -> array[i];
            };
        }
        return new String(array);
    }

}
