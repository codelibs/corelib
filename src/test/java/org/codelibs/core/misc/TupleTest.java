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
 * Tests for {@link Tuple3}, {@link Tuple4} and {@link Tuple5}.
 */
public class TupleTest {

    /**
     * @throws Exception
     */
    @Test
    public void testTuple3() throws Exception {
        final Tuple3<String, Integer, String> tuple = Tuple3.tuple3("a", 1, null);
        assertEquals(tuple, new Tuple3<>("a", 1, null));
        assertEquals(new Tuple3<>(), new Tuple3<>(null, null, null));
        assertNotEquals(tuple, new Tuple3<>("x", 1, null));
        assertNotEquals(tuple, new Tuple3<>("a", 2, null));
        assertNotEquals(tuple, new Tuple3<>("a", 1, "x"));
        assertNotEquals(tuple, null);
        assertEquals(123039, tuple.hashCode());
        assertEquals(29791, new Tuple3<>().hashCode());
        assertEquals("{a, 1, null}", tuple.toString());
    }

    /**
     * @throws Exception
     */
    @Test
    public void testTuple4() throws Exception {
        final Tuple4<String, Integer, String, String> tuple = Tuple4.tuple4("a", 1, null, "b");
        assertEquals(tuple, new Tuple4<>("a", 1, null, "b"));
        assertNotEquals(tuple, new Tuple4<>("x", 1, null, "b"));
        assertNotEquals(tuple, new Tuple4<>("a", 2, null, "b"));
        assertNotEquals(tuple, new Tuple4<>("a", 1, "x", "b"));
        assertNotEquals(tuple, new Tuple4<>("a", 1, null, "x"));
        assertNotEquals(tuple, null);
        assertEquals(3814307, tuple.hashCode());
        assertEquals(923521, new Tuple4<>().hashCode());
        assertEquals("{a, 1, null, b}", tuple.toString());
    }

    /**
     * @throws Exception
     */
    @Test
    public void testTuple5() throws Exception {
        final Tuple5<String, Integer, String, String, Boolean> tuple = Tuple5.tuple5("a", 1, null, "b", true);
        assertEquals(tuple, new Tuple5<>("a", 1, null, "b", true));
        assertNotEquals(tuple, new Tuple5<>("x", 1, null, "b", true));
        assertNotEquals(tuple, new Tuple5<>("a", 2, null, "b", true));
        assertNotEquals(tuple, new Tuple5<>("a", 1, "x", "b", true));
        assertNotEquals(tuple, new Tuple5<>("a", 1, null, "x", true));
        assertNotEquals(tuple, new Tuple5<>("a", 1, null, "b", false));
        assertNotEquals(tuple, null);
        assertEquals(118244748, tuple.hashCode());
        assertEquals(28629151, new Tuple5<>().hashCode());
        assertEquals("{a, 1, null, b, true}", tuple.toString());
    }

}
