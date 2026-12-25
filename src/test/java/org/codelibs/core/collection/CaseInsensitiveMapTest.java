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
package org.codelibs.core.collection;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 */
public class CaseInsensitiveMapTest {

    CaseInsensitiveMap<String> map;

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        map = new CaseInsensitiveMap<String>();
        map.put("one", "1");
        map.put("two", "2");
    }

    /**
     * @throws Exception
     */
    @After
    public void tearDown() throws Exception {
        map = null;
    }

    /**
     * @throws Exception
     */
    @Test
    public void testContainsKey() throws Exception {
        assertThat(map.containsKey("ONE"), is(true));
        assertThat(map.containsKey("one"), is(true));
        assertThat(map.containsKey("onex"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGet() throws Exception {
        assertThat(map.get("ONE"), is("1"));
        assertThat(map.get("One"), is("1"));
        assertThat(map.get("hoge"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testPut() throws Exception {
        assertThat(map.put("One", "11"), is("1"));
        assertThat(map.get("one"), is("11"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemove() throws Exception {
        assertThat(map.remove("ONE"), is("1"));
        assertThat(map.size(), is(1));
        assertThat(map.remove("dummy"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testPutAll() throws Exception {
        final Map<String, String> m = new HashMap<String, String>();
        m.put("three", "3");
        m.put("four", "4");
        map.putAll(m);
        assertThat(map.get("THREE"), is("3"));
        assertThat(map.get("FOUR"), is("4"));
        assertThat(map.size(), is(4));
    }

    /**
     * A {@literal null} key must be supported the same way the parent {@link ArrayMap} supports it.
     *
     * @throws Exception
     */
    @Test
    public void testNullKey() throws Exception {
        assertThat(map.put(null, "nullValue"), is(nullValue()));
        assertThat(map.containsKey(null), is(true));
        assertThat(map.get(null), is("nullValue"));
        assertThat(map.remove(null), is("nullValue"));
        assertThat(map.containsKey(null), is(not(true)));
    }

    /**
     * Key folding must be locale-independent (e.g. the Turkish dotless-i must not break
     * case-insensitive lookups of ASCII keys).
     *
     * @throws Exception
     */
    @Test
    public void testLocaleIndependentKey() throws Exception {
        final Locale defaultLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"));
            final CaseInsensitiveMap<String> m = new CaseInsensitiveMap<String>();
            m.put("ID", "value");
            assertThat(m.get("id"), is("value"));
            assertThat(m.containsKey("id"), is(true));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    /**
     * @throws Exception
     */
    @Test
    public void testClone() throws Exception {
        final Object copy = map.clone();
        assertThat(copy, is(instanceOf(CaseInsensitiveMap.class)));
        @SuppressWarnings("unchecked")
        final CaseInsensitiveMap<String> m = (CaseInsensitiveMap<String>) copy;
        assertThat(m.get("ONE"), is("1"));
        m.put("Three", "3");
        assertThat(m.get("THREE"), is("3"));
        assertThat(map.containsKey("three"), is(false));
        assertThat(map.size(), is(2));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testKeySetRemove() throws Exception {
        final Set<String> keys = map.keySet();
        assertThat(keys.contains("ONE"), is(true));
        assertThat(keys.remove("ONE"), is(true));
        assertThat(keys.remove("ONE"), is(false));
        assertThat(map.containsKey("one"), is(false));
        map.put("three", null);
        assertThat(keys.remove("THREE"), is(true));
        assertThat(keys.size(), is(1));
        keys.clear();
        assertThat(map.size(), is(0));
    }

    /**
     * The result does not depend on which of the two collections is larger.
     *
     * @throws Exception
     */
    @Test
    public void testKeySetRemoveAll() throws Exception {
        assertThat(map.keySet().removeAll(List.of("ONE")), is(true));
        assertThat(map.toString(), is("{two=2}"));
        assertThat(map.keySet().removeAll(List.of("TWO", "x", "y")), is(true));
        assertThat(map.isEmpty(), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testKeySetRetainAll() throws Exception {
        assertThat(map.keySet().retainAll(List.of("ONE")), is(true));
        assertThat(map.toString(), is("{one=1}"));
        assertThat(map.keySet().retainAll(map.keySet()), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testEntrySetIsCaseInsensitive() throws Exception {
        assertThat(map.entrySet().contains(new SimpleEntry<>("ONE", "1")), is(true));
        assertThat(map.entrySet().remove(new SimpleEntry<>("ONE", "x")), is(false));
        assertThat(map.entrySet().remove(new SimpleEntry<>("ONE", "1")), is(true));
        assertThat(map.toString(), is("{two=2}"));
    }

}
