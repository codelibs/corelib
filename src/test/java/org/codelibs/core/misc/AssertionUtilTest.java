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

import static org.codelibs.core.misc.AssertionUtil.assertArgument;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentArrayIndex;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;
import static org.codelibs.core.misc.AssertionUtil.assertIndex;
import static org.codelibs.core.misc.AssertionUtil.assertState;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.codelibs.core.exception.ClIllegalArgumentException;
import org.codelibs.core.exception.ClIllegalStateException;
import org.codelibs.core.exception.ClIndexOutOfBoundsException;
import org.codelibs.core.exception.EmptyArgumentException;
import org.codelibs.core.exception.NullArgumentException;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

/**
 * @author wyukawa
 *
 */
public class AssertionUtilTest {

    /**
     * Test method for
     * {@link org.codelibs.core.misc.AssertionUtil#assertArgumentNotNull(java.lang.String, java.lang.Object)}
     * .
     */
    @Test
    public void testAssertArgumentNotNull() {
        final NullArgumentException e = assertThrows(NullArgumentException.class, () -> assertArgumentNotNull("hoge", null));
        assertEquals("[ECL0008]argument[hoge] is null.", e.getMessage());
        assertArgumentNotNull("hoge", "");
    }

    /**
     * Test method for
     * {@link org.codelibs.core.misc.AssertionUtil#assertArgument(String, boolean, String)}
     * .
     */
    @Test
    public void testAssertArgument() {
        final ClIllegalArgumentException e =
                assertThrows(ClIllegalArgumentException.class, () -> assertArgument("hoge", false, "hogeだからです。"));
        assertEquals("[ECL0009]argument[hoge] is illegal. because hogeだからです。.", e.getMessage());
        assertArgument("hoge", true, "hogeだからです。");
    }

    /**
     * Test method for
     * {@link org.codelibs.core.misc.AssertionUtil#assertState(boolean, String)} .
     */
    @Test
    public void testAssertState() {
        final ClIllegalStateException e = assertThrows(ClIllegalStateException.class, () -> assertState(false, "hogeだからです。"));
        assertEquals("hogeだからです。", e.getMessage());
        assertState(true, "hogeだからです。");
    }

    /**
     * Test method for
     * {@link org.codelibs.core.misc.AssertionUtil#assertIndex(boolean, String)} .
     */
    @Test
    public void testAssertIndex() {
        final ClIndexOutOfBoundsException e = assertThrows(ClIndexOutOfBoundsException.class, () -> assertIndex(false, "hogeだからです。"));
        assertEquals("hogeだからです。", e.getMessage());
        assertIndex(true, "hogeだからです。");
    }

    /**
     * Test method for the string overloads of {@code assertArgumentNotEmpty}.
     */
    @Test
    public void testAssertArgumentNotEmpty_string() {
        assertEmpty("ECL0010", () -> assertArgumentNotEmpty("hoge", (String) null));
        assertEmpty("ECL0010", () -> assertArgumentNotEmpty("hoge", ""));
        assertEmpty("ECL0010", () -> assertArgumentNotEmpty("hoge", (CharSequence) null));
        assertEmpty("ECL0010", () -> assertArgumentNotEmpty("hoge", new StringBuilder()));
        assertArgumentNotEmpty("hoge", "a");
        assertArgumentNotEmpty("hoge", new StringBuilder("a"));
    }

    /**
     * Test method for the array overloads of {@code assertArgumentNotEmpty}.
     */
    @Test
    public void testAssertArgumentNotEmpty_array() {
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (Object[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new Object[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (boolean[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new boolean[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (byte[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new byte[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (short[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new short[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (int[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new int[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (long[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new long[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (float[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new float[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (double[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new double[0]));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", (char[]) null));
        assertEmpty("ECL0011", () -> assertArgumentNotEmpty("hoge", new char[0]));

        assertArgumentNotEmpty("hoge", new Object[1]);
        assertArgumentNotEmpty("hoge", new boolean[1]);
        assertArgumentNotEmpty("hoge", new byte[1]);
        assertArgumentNotEmpty("hoge", new short[1]);
        assertArgumentNotEmpty("hoge", new int[1]);
        assertArgumentNotEmpty("hoge", new long[1]);
        assertArgumentNotEmpty("hoge", new float[1]);
        assertArgumentNotEmpty("hoge", new double[1]);
        assertArgumentNotEmpty("hoge", new char[1]);
    }

    /**
     * Test method for the collection and map overloads of {@code assertArgumentNotEmpty}.
     */
    @Test
    public void testAssertArgumentNotEmpty_collectionAndMap() {
        assertEmpty("ECL0012", () -> assertArgumentNotEmpty("hoge", (List<?>) null));
        assertEmpty("ECL0012", () -> assertArgumentNotEmpty("hoge", Collections.emptyList()));
        assertEmpty("ECL0013", () -> assertArgumentNotEmpty("hoge", (Map<?, ?>) null));
        assertEmpty("ECL0013", () -> assertArgumentNotEmpty("hoge", Collections.emptyMap()));
        assertArgumentNotEmpty("hoge", List.of("a"));
        assertArgumentNotEmpty("hoge", Map.of("a", "b"));
    }

    /**
     * Test method for
     * {@link org.codelibs.core.misc.AssertionUtil#assertArgumentArrayIndex(String, int, int)} .
     */
    @Test
    public void testAssertArgumentArrayIndex() {
        assertArgumentArrayIndex("hoge", 0, 3);
        assertArgumentArrayIndex("hoge", 2, 3);

        final ClIllegalArgumentException negative =
                assertThrows(ClIllegalArgumentException.class, () -> assertArgumentArrayIndex("hoge", -1, 3));
        assertTrue(negative.getMessage(), negative.getMessage().startsWith("[ECL0014]argument[hoge]"));
        assertTrue(negative.getMessage(), negative.getMessage().contains("negative"));
        assertFalse(negative.getMessage(), negative.getMessage().contains("is null"));

        // the size is shown as it is, without grouping separators
        final ClIllegalArgumentException tooLarge =
                assertThrows(ClIllegalArgumentException.class, () -> assertArgumentArrayIndex("hoge", 1234567, 1234567));
        assertTrue(tooLarge.getMessage(), tooLarge.getMessage().startsWith("[ECL0015]argument[hoge]"));
        assertTrue(tooLarge.getMessage(), tooLarge.getMessage().contains("[1234567]"));
        assertFalse(tooLarge.getMessage(), tooLarge.getMessage().contains("is null"));
    }

    private static void assertEmpty(final String code, final ThrowingRunnable runnable) {
        final EmptyArgumentException e = assertThrows(EmptyArgumentException.class, runnable);
        assertTrue(e.getMessage(), e.getMessage().startsWith("[" + code + "]argument[hoge] is null or empty"));
    }

}
