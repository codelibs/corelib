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
package org.codelibs.core.beans.util;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.codelibs.core.exception.IllegalKeyOfBeanMapException;
import org.junit.Test;

/**
 * @author higa
 */
public class BeanMapTest {

    /**
     * @throws Exception
     */
    @Test
    public void testGet() throws Exception {
        final BeanMap map = new BeanMap();
        map.put("aaa", 1);
        map.put("bbb", 2);
        assertThat(map.get("aaa"), is((Object) 1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGet_NotContains() throws Exception {
        final BeanMap map = new BeanMap();
        map.put("aaa", 1);
        map.put("bbb", 2);
        final IllegalKeyOfBeanMapException e = assertThrows(IllegalKeyOfBeanMapException.class, () -> map.get("xxx"));
        assertThat(e.getMessage(), is("[ECL0016]key[xxx] is not included in this BeanMap : {aaa=1, bbb=2}."));
    }

    /**
     * Comparing with a map that has other keys returns false instead of throwing.
     */
    @Test
    public void testEqualsAndHashCode() {
        final BeanMap map = new BeanMap();
        map.put("a", 1);
        final BeanMap other = new BeanMap();
        other.put("b", 1);
        assertThat(map.equals(other), is(false));
        assertThat(new HashMap<>(Map.of("a", 1)).equals(map), is(true));
        assertThat(map.equals(new HashMap<>(Map.of("b", 1))), is(false));
        assertThat(map.equals(new HashMap<>(Map.of("a", 1))), is(true));
        assertThat(map.equals(null), is(false));
        assertThat(map.hashCode(), is(Map.of("a", 1).hashCode()));
    }

}
