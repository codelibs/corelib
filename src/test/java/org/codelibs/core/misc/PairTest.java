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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/**
 * Tests for {@link Pair}.
 */
public class PairTest {

    /**
     * @throws Exception
     */
    @Test
    public void testEquals() throws Exception {
        final Pair<String, Integer> pair = Pair.pair("a", 1);
        assertEquals(pair, pair);
        assertEquals(pair, new Pair<>("a", 1));
        assertEquals(new Pair<>(), new Pair<>(null, null));
        assertNotEquals(pair, new Pair<>("b", 1));
        assertNotEquals(pair, new Pair<>("a", 2));
        assertNotEquals(pair, new Pair<>(null, 1));
        assertNotEquals(pair, new Pair<>("a", null));
        assertNotEquals(new Pair<>(null, 1), pair);
        assertNotEquals(new Pair<>("a", null), pair);
        assertNotEquals(pair, null);
        assertNotEquals(pair, "a");
        assertNotEquals(pair, new Pair<String, Integer>("a", 1) {
        });
    }

    /**
     * @throws Exception
     */
    @Test
    public void testHashCode() throws Exception {
        assertEquals(3969, new Pair<>("a", 1).hashCode());
        assertEquals(961, new Pair<>().hashCode());
        final int[] array = new int[] { 1 };
        assertEquals(31 * (31 + array.hashCode()), new Pair<>(array, null).hashCode());
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToString() throws Exception {
        assertEquals("{a, null}", new Pair<>("a", null).toString());
    }

}
