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

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Utility class for {@link Locale}.
 *
 * @author higa
 */
public abstract class LocaleUtil {

    /**
     * Do not instantiate.
     */
    protected LocaleUtil() {
    }

    /**
     * Returns a {@link Locale}.
     * <p>
     * The accepted format is {@code language[_country[_variant]]}, with underscores as separators. Other formats are not
     * interpreted; use {@link Locale#forLanguageTag(String)} for BCP 47 tags such as {@code en-US}.
     * </p>
     *
     * @param localeStr
     *            A string representing the locale
     * @return {@link Locale}, or the {@linkplain #getDefault() default locale} if the string is {@code null} or empty
     */
    public static Locale getLocale(final String localeStr) {
        if (localeStr == null || localeStr.isEmpty()) {
            return LocaleUtil.getDefault();
        }

        final String[] parts = localeStr.split("_", 3);

        return switch (parts.length) {
        case 1 -> Locale.of(parts[0]);
        case 2 -> Locale.of(parts[0], parts[1]);
        default -> Locale.of(parts[0], parts[1], parts[2]);
        };
    }

    private static volatile Supplier<Locale> defaultLocaleSupplier;

    /**
     * Returns the default locale of this library. This is not {@link Locale#getDefault()}: it is {@link Locale#ENGLISH}
     * unless a supplier set by {@link #setDefault(Supplier)} returns another locale.
     *
     * @return the default locale, never {@code null}
     */
    public static Locale getDefault() {
        final Supplier<Locale> supplier = defaultLocaleSupplier; // read once, it can be changed meanwhile
        final Locale locale = supplier == null ? null : supplier.get();
        return locale == null ? Locale.ENGLISH : locale;
    }

    /**
     * Sets the default locale supplier.
     *
     * @param localeSupplier
     *            the supplier for the default locale, or {@code null} to reset it to {@link Locale#ENGLISH}
     */
    public static void setDefault(final Supplier<Locale> localeSupplier) {
        defaultLocaleSupplier = localeSupplier;
    }
}
