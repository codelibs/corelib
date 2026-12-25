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
package org.codelibs.core.io;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Supplier;

import org.junit.Test;

/**
 * @author higa
 *
 */
public class ResourceBundleUtilTest {

    /**
     * A locale without a bundle of its own gets the base bundle, not the one of the JVM locale.
     */
    @Test
    public void testGetBundle_noFallbackToTheJvmLocale() {
        final Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.JAPAN);
            ResourceBundle.clearCache();
            assertThat(ResourceBundleUtil.getBundle("MSGMessages").getLocale(), is(Locale.ROOT));
            assertThat(ResourceBundleUtil.getBundle("MSGMessages", Locale.ENGLISH).getLocale(), is(Locale.ROOT));
            assertThat(ResourceBundleUtil.getBundle("MSGMessages", Locale.JAPANESE).getLocale(), is(Locale.JAPANESE));
        } finally {
            Locale.setDefault(original);
            ResourceBundle.clearCache();
        }
    }

    /**
     * @throws Exception
     */
    @Test
    public void testConvertMap() throws Exception {
        final ResourceBundle bundle = ResourceBundleUtil.getBundle("CLMessages", null);
        final Map<String, String> map = ResourceBundleUtil.convertMap(bundle);
        final String value = map.get("ECL0001");
        System.out.println(value);
        assertThat(value, is(notNullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetBundle() throws Exception {
        final ResourceBundle bundle = ResourceBundleUtil.getBundle("CLMessages", null, this.getClass().getClassLoader());
        assertThat(bundle, is(notNullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetString() throws Exception {
        final ResourceBundle bundle = ResourceBundleUtil.getBundle("CLMessages");
        assertThat(ResourceBundleUtil.getString(bundle, "ECL0001"), is(notNullValue()));
        assertThat(ResourceBundleUtil.getString(bundle, "no.such.key"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetBundle_Missing() throws Exception {
        assertThat(ResourceBundleUtil.getBundle("nope"), is(nullValue()));
    }

    /**
     * Only a missing key or a value which is not a string yields null; other failures are propagated.
     *
     * @throws Exception
     */
    @Test
    public void testGetString_Failure() throws Exception {
        final ResourceBundle notString = new SingleValueBundle(() -> Integer.valueOf(1));
        assertThat(ResourceBundleUtil.getString(notString, "key"), is(nullValue()));

        final ResourceBundle broken = new SingleValueBundle(() -> {
            throw new IllegalStateException("broken");
        });
        assertThrows(IllegalStateException.class, () -> ResourceBundleUtil.getString(broken, "key"));
    }

    private static class SingleValueBundle extends ResourceBundle {

        private final Supplier<Object> value;

        SingleValueBundle(final Supplier<Object> value) {
            this.value = value;
        }

        @Override
        protected Object handleGetObject(final String key) {
            return value.get();
        }

        @Override
        public Enumeration<String> getKeys() {
            return Collections.emptyEnumeration();
        }
    }

}
