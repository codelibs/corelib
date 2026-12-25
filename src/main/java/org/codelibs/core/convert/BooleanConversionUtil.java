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

import java.util.Locale;

/**
 * Utility class for conversions related to {@link Boolean}.
 *
 * @author higa
 */
public abstract class BooleanConversionUtil {

    /**
     * Do not instantiate.
     */
    protected BooleanConversionUtil() {
    }

    /**
     * Converts to {@link Boolean}.
     * <p>
     * A number is {@literal true} unless it is zero or NaN. A string is {@literal false} if it is {@literal "false"} (in any case) or
     * {@literal "0"}, {@literal null} if it is empty, and {@literal true} otherwise. Any other object is {@literal true}.
     * </p>
     *
     * @param o
     *            The object to convert
     * @return The converted {@link Boolean}
     */
    public static Boolean toBoolean(final Object o) {
        return switch (o) {
        case null -> null;
        case Boolean b -> b;
        case Number n -> n.doubleValue() != 0 && !Double.isNaN(n.doubleValue());
        case String s -> switch (s.toLowerCase(Locale.ROOT)) {
        case "" -> null;
        case "false", "0" -> Boolean.FALSE;
        default -> Boolean.TRUE;
        };
        default -> Boolean.TRUE;
        };
    }

    /**
     * Converts to {@literal boolean}.
     *
     * @param o
     *            The object to convert
     * @return The converted {@literal boolean}
     */
    public static boolean toPrimitiveBoolean(final Object o) {
        final Boolean b = toBoolean(o);
        if (b != null) {
            return b;
        }
        return false;
    }

}
