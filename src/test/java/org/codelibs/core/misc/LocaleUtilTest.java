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

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class LocaleUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testGetLocale() throws Exception {
        assertEquals("1", LocaleUtil.getDefault(), LocaleUtil.getLocale(null));
        assertEquals("2", Locale.JAPANESE, LocaleUtil.getLocale("ja"));
        assertEquals("3", Locale.JAPAN, LocaleUtil.getLocale("ja_JP"));
        assertEquals("4", Locale.of("ja", "JP", "osaka"), LocaleUtil.getLocale("ja_JP_osaka"));
        assertEquals("5", Locale.ENGLISH, LocaleUtil.getLocale(""));
    }

    /**
     * @throws Exception
     */
    public void testGetDefault() throws Exception {
        assertEquals(Locale.ENGLISH, LocaleUtil.getDefault());

        LocaleUtil.setDefault(() -> Locale.FRANCE);
        assertEquals(Locale.FRANCE, LocaleUtil.getDefault());
        assertEquals(Locale.FRANCE, LocaleUtil.getLocale(null));

        LocaleUtil.setDefault(null);
        assertEquals(Locale.ENGLISH, LocaleUtil.getDefault());
    }

    /**
     * @throws Exception
     */
    public void testGetDefault_supplierReturnsNull() throws Exception {
        LocaleUtil.setDefault(() -> null);
        assertEquals(Locale.ENGLISH, LocaleUtil.getDefault());
    }

    @Override
    protected void tearDown() throws Exception {
        LocaleUtil.setDefault(null);
    }
}
