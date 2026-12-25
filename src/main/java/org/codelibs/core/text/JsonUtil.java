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
package org.codelibs.core.text;

import java.util.HexFormat;

/**
 * JSON utilities.
 *
 * @author shinsuke
 *
 */
public class JsonUtil {

    /**
     * Default constructor.
     */
    protected JsonUtil() {
    }

    /**
     * Escapes a value as Json string.
     *
     * @param value input
     * @return escaped string.
     */
    public static String escape(final String value) {
        if (value == null) {
            return null;
        }

        final int len = value.length();
        final StringBuilder buf = new StringBuilder(len * 2);

        for (int i = 0; i < len; i++) {
            final char c = value.charAt(i);
            switch (c) {
            case '\\', '"', '/' -> buf.append('\\').append(c);
            case '\b' -> buf.append("\\b");
            case '\t' -> buf.append("\\t");
            case '\n' -> buf.append("\\n");
            case '\f' -> buf.append("\\f");
            case '\r' -> buf.append("\\r");
            default -> {
                if (c < ' ') {
                    buf.append("\\u").append(HexFormat.of().toHexDigits(c));
                } else {
                    buf.append(c);
                }
            }
            }
        }
        return buf.toString();
    }

}
