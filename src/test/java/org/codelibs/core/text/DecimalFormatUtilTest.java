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

import java.util.Locale;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class DecimalFormatUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testNormalize() throws Exception {
        assertEquals("1", "1000.00", DecimalFormatUtil.normalize("1,000.00", Locale.JAPAN));
        assertEquals("2", "1000", DecimalFormatUtil.normalize("1,000", Locale.JAPAN));
        assertEquals("3", "1000.00", DecimalFormatUtil.normalize("1.000,00", Locale.GERMAN));
    }

    /**
     * French groups digits with U+202F, which is usually typed as a space or a no-break space.
     *
     * @throws Exception
     */
    public void testNormalizeSpaceGroupingSeparator() throws Exception {
        for (final String input : new String[] { "1\u202f234,5", "1\u00a0234,5", "1 234,5" }) {
            assertEquals(input, "1234.5", DecimalFormatUtil.normalize(input, Locale.FRANCE));
        }
    }

    /**
     * Swiss German groups digits with U+2019, which is usually typed as an apostrophe.
     *
     * @throws Exception
     */
    public void testNormalizeApostropheGroupingSeparator() throws Exception {
        final Locale locale = Locale.of("de", "CH");
        assertEquals("1234.5", DecimalFormatUtil.normalize("1\u2019234.5", locale));
        assertEquals("1234.5", DecimalFormatUtil.normalize("1'234.5", locale));
    }

    /**
     * Characters that are not the grouping separator of the locale are kept.
     *
     * @throws Exception
     */
    public void testNormalizeKeepsOtherCharacters() throws Exception {
        assertEquals("1 000'000", DecimalFormatUtil.normalize("1 000'000", Locale.JAPAN));
    }
}
