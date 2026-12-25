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
package org.codelibs.core;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Constants class.
 *
 * @author shinsuke
 *
 */
public class CoreLibConstants {

    /**
     * UTF-8
     */
    public static final String UTF_8 = "UTF-8";

    /**
     * UTF-8 Charset.
     */
    public static final Charset CHARSET_UTF_8 = StandardCharsets.UTF_8;

    /**
     * ISO 8601 basic format: yyyyMMdd'T'HHmmss.SSSZ
     */
    public static final String DATE_FORMAT_ISO_8601_BASIC = "yyyyMMdd'T'HHmmss.SSSZ";

    /**
     * ISO 8601 extended date and time with an offset: yyyy-MM-dd'T'HH:mm:ss.SSSZ
     * <p>
     * The offset is written without a colon (for example {@literal +0900}), so the result is not strictly in the ISO 8601 extended
     * format, and {@link java.time.OffsetDateTime#parse(CharSequence)} rejects it. For strict ISO 8601, use {@literal XXX} instead of
     * {@literal Z}, or {@link java.time.format.DateTimeFormatter#ISO_OFFSET_DATE_TIME}.
     * </p>
     */
    public static final String DATE_FORMAT_ISO_8601_EXTEND = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

    /**
     * ISO 8601 extended UTC format: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
     * <p>
     * {@literal 'Z'} is a literal, so set the time zone of the formatter to UTC. Otherwise the time is formatted and parsed in the
     * default time zone.
     * </p>
     */
    public static final String DATE_FORMAT_ISO_8601_EXTEND_UTC = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    /**
     * Digit only date format: yyyyMMddHHmmss
     */
    public static final String DATE_FORMAT_DIGIT_ONLY = "yyyyMMddHHmmss";

    /**
     * Do not instantiate.
     */
    protected CoreLibConstants() {
    }
}
