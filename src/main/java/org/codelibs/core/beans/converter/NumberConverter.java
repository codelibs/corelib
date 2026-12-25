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

import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParsePosition;

import java.util.Currency;
import java.util.Locale;

import org.codelibs.core.beans.Converter;
import org.codelibs.core.exception.ParseRuntimeException;
import org.codelibs.core.lang.StringUtil;
import org.codelibs.core.misc.LocaleUtil;
import org.codelibs.core.text.DecimalFormatSymbolsUtil;

/**
 * Converter for numbers.
 *
 * @author higa
 */
public class NumberConverter implements Converter {

    /**
     * The pattern for numbers.
     */
    protected String pattern;

    /**
     * Constructs an instance.
     *
     * @param pattern
     *            the pattern for numbers
     */
    public NumberConverter(final String pattern) {
        assertArgumentNotEmpty("pattern", pattern);
        this.pattern = pattern;
    }

    @Override
    public Object getAsObject(final String value) {
        if (StringUtil.isEmpty(value)) {
            return null;
        }
        // the pattern may have leading or trailing spaces of its own, so try the text as it is first
        Number number = parse(value);
        if (number == null) {
            number = parse(value.trim());
        }
        if (number == null) {
            throw new ParseRuntimeException(value);
        }
        return number;
    }

    @Override
    public String getAsString(final Object value) {
        if (value == null) {
            return null;
        }
        return createDecimalFormat().format(value);
    }

    @Override
    public boolean isTarget(final Class<?> clazz) {
        assertArgumentNotNull("clazz", clazz);
        return Number.class.isAssignableFrom(clazz);
    }

    private Number parse(final String text) {
        final ParsePosition position = new ParsePosition(0);
        final Number number = createDecimalFormat().parse(text, position);
        // parse() stops at the first character that it does not know, which would silently drop the rest
        return number != null && text.substring(position.getIndex()).isBlank() ? number : null;
    }

    private DecimalFormat createDecimalFormat() {
        // the symbols of LocaleUtil, not of the JVM locale
        final DecimalFormatSymbols symbols = DecimalFormatSymbolsUtil.getDecimalFormatSymbols();
        // a locale without a country (the default, English) has no currency, so take the one of the JVM
        final Locale formatLocale = Locale.getDefault(Locale.Category.FORMAT);
        if (LocaleUtil.getDefault().getCountry().isEmpty() && !formatLocale.getCountry().isEmpty()) {
            final Currency currency = Currency.getInstance(formatLocale);
            if (currency != null) {
                symbols.setCurrency(currency);
            }
        }
        return new DecimalFormat(pattern, symbols);
    }

}
