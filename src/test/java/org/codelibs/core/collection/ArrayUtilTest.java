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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.codelibs.core.exception.ClIllegalArgumentException;
import org.junit.Test;

/**
 * @author higa
 *
 */
public class ArrayUtilTest {

    /**
     * @throws Exception
     */
    @Test
    public void testAsArray() throws Exception {
        assertArrayEquals(new int[] { 1, 2 }, ArrayUtil.asIntArray(1, 2));
        assertArrayEquals(new Object[] { "a", 2 }, ArrayUtil.asArray("a", 2));
        assertArrayEquals(new String[] { "a", "b" }, ArrayUtil.asArray("a", "b"));
        assertArrayEquals(new Integer[] { 1, 2 }, ArrayUtil.asArray(1, 2));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddAll() throws Exception {
        final String[] array = new String[] { "111" };
        final String[] newArray = ArrayUtil.add(array, "222");
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is("111"));
        assertThat(newArray[1], is("222"));

        final String[] emptyArray = new String[0];
        assertThat(ArrayUtil.addAll((Object[]) null, (Object[]) null), is(nullValue()));
        assertThat(ArrayUtil.addAll(null, emptyArray).length, is(0));
        assertThat(ArrayUtil.addAll(emptyArray, null), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, null), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, emptyArray), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, array), is(sameInstance(array)));
        assertThat(ArrayUtil.addAll(array, emptyArray), is(sameInstance(array)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddAll2() throws Exception {
        String[] a = new String[] { "1", "2" };
        final String[] b = new String[] { "3" };
        a = ArrayUtil.addAll(a, b);
        assertThat(a.length, is(3));
        assertThat(a[0], is("1"));
        assertThat(a[1], is("2"));
        assertThat(a[2], is("3"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddAll_int() throws Exception {
        final int[] array = new int[] { 111 };
        final int[] newArray = ArrayUtil.add(array, 222);
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is(111));
        assertThat(newArray[1], is(222));

        final int[] emptyArray = new int[0];
        assertThat(ArrayUtil.addAll((int[]) null, (int[]) null), is(nullValue()));
        assertThat(ArrayUtil.addAll(null, emptyArray).length, is(0));
        assertThat(ArrayUtil.addAll(emptyArray, null), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, null), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, emptyArray), is(sameInstance(emptyArray)));
        assertThat(ArrayUtil.addAll(emptyArray, array), is(sameInstance(array)));
        assertThat(ArrayUtil.addAll(array, emptyArray), is(sameInstance(array)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAdd_int() throws Exception {
        final int[] array = new int[] { 1 };
        final int[] newArray = ArrayUtil.add(array, 2);
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is(1));
        assertThat(newArray[1], is(2));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIndexOf() throws Exception {
        final String[] array = new String[] { "111", "222", "333", "222" };
        assertThat(ArrayUtil.indexOf(array, "222"), is(1));
        assertThat(ArrayUtil.indexOf(array, "222", 2), is(3));
        assertThat(ArrayUtil.indexOf(array, new Object()), is(-1));
        assertThat(ArrayUtil.indexOf(array, null), is(-1));
        array[1] = null;
        assertThat(ArrayUtil.indexOf(array, null), is(1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIndexOf_character() throws Exception {
        final char[] array = new char[] { 'a', 'b', 'c' };
        assertThat(ArrayUtil.indexOf(array, 'a'), is(0));
        assertThat(ArrayUtil.indexOf(array, 'd'), is(-1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemoveFirst() throws Exception {
        final String[] array = new String[] { "111", "222", "333" };
        final String[] newArray = ArrayUtil.remove(array, "111");
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is("222"));
        assertThat(newArray[1], is("333"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemoveMiddle() throws Exception {
        final String[] array = new String[] { "111", "222", "333" };
        final String[] newArray = ArrayUtil.remove(array, "222");
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is("111"));
        assertThat(newArray[1], is("333"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemoveLast() throws Exception {
        final String[] array = new String[] { "111", "222", "333" };
        final String[] newArray = ArrayUtil.remove(array, "333");
        assertThat(newArray.length, is(2));
        assertThat(newArray[0], is("111"));
        assertThat(newArray[1], is("222"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemoveNothing() throws Exception {
        final String[] array = new String[] { "111", "222", "333" };
        final String[] newArray = ArrayUtil.remove(array, "444");
        assertThat(newArray, is(sameInstance(array)));
    }

    /**
     *
     */
    @Test
    public void testIsEmpty() {
        assertTrue(ArrayUtil.isEmpty((Object[]) null));
        assertTrue(ArrayUtil.isEmpty(new Object[] {}));
        assertFalse(ArrayUtil.isEmpty(new Object[] { "" }));
        assertFalse(ArrayUtil.isEmpty(new Object[] { "aaa" }));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testContains() throws Exception {
        assertThat(ArrayUtil.contains(new Object[] { "1" }, "1"), is(true));
        assertThat(ArrayUtil.contains(new Object[] { "1" }, "2"), is(not(true)));
        assertThat(ArrayUtil.contains(new Object[] { "2", "1" }, "1"), is(true));
        assertThat(ArrayUtil.contains((Object[]) null, "1"), is(not(true)));
        assertThat(ArrayUtil.contains((Object[]) null, null), is(not(true)));
        assertThat(ArrayUtil.contains(new Object[] { null }, null), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testContains_character() throws Exception {
        assertThat(ArrayUtil.contains(new char[] { '1', '2' }, '1'), is(true));
        assertThat(ArrayUtil.contains(new char[] { '1' }, '2'), is(not(true)));
        assertThat(ArrayUtil.contains(new char[] { '2', '1' }, '1'), is(true));
        assertThat(ArrayUtil.contains((char[]) null, '1'), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testEqualsIgnoreSequence() throws Exception {
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1" }, new Object[] { "1" }), is(true));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1", "2", "3" }, new Object[] { "2", "3", "1" }), is(true));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1" }, new Object[] { "2" }), is(not(true)));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1" }, new Object[] {}), is(not(true)));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { Integer.valueOf("1") }, new Object[] { "1" }), is(not(true)));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1", "1" }, new Object[] { "1", "2" }), is(not(true)));
        assertThat(ArrayUtil.equalsIgnoreSequence(new Object[] { "1", "2", "1", "2" }, new Object[] { "2", "2", "1", "1" }), is(true));

        assertThat(ArrayUtil.equalsIgnoreSequence(null, null), is(true));
        assertThat(ArrayUtil.equalsIgnoreSequence(null, new Object[] {}), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToObjectArray() throws Exception {
        final Object[] a = ArrayUtil.toObjectArray(new int[] { 1, 5, 2 });
        assertArrayEquals(new Integer[] { Integer.valueOf(1), Integer.valueOf(5), Integer.valueOf(2) }, a);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToObjectArray_NoArray() throws Exception {
        final ClIllegalArgumentException e = assertThrows(ClIllegalArgumentException.class, () -> ArrayUtil.toObjectArray("a"));
        assertThat(e.getMessage(), is("[ECL0009]argument[array] is illegal. because Argument(a) is not an array.."));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToList() throws Exception {
        final Object a = new int[] { 1, 5 };
        final List<Integer> list = ArrayUtil.toList(a);
        assertThat(list.get(0), is(Integer.valueOf(1)));
        assertThat(list.get(1), is(Integer.valueOf(5)));
    }

    /**
     *
     */
    @Test
    public void testIsArray() {
        assertFalse(ArrayUtil.isArray(null));
        assertFalse(ArrayUtil.isArray("hoge"));
        assertTrue(ArrayUtil.isArray(new Object[] {}));
        assertTrue(ArrayUtil.isArray(new Object[] { "" }));
        assertTrue(ArrayUtil.isArray(new Object[] { "aaa" }));
    }

    /**
     *
     */
    @Test
    public void testIsNotArray() {
        assertTrue(ArrayUtil.isNotArray(null));
        assertTrue(ArrayUtil.isNotArray("hoge"));
        assertFalse(ArrayUtil.isNotArray(new Object[] {}));
        assertFalse(ArrayUtil.isNotArray(new Object[] { "" }));
        assertFalse(ArrayUtil.isNotArray(new Object[] { "aaa" }));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToList_NoArray() throws Exception {
        final ClIllegalArgumentException e = assertThrows(ClIllegalArgumentException.class, () -> ArrayUtil.toList("a"));
        assertThat(e.getMessage(), is("[ECL0009]argument[array] is illegal. because Argument(a) is not an array.."));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToObjectArray_ObjectArray() throws Exception {
        final String[] source = { "a", null };
        final Object[] result = ArrayUtil.toObjectArray(source);
        assertNotSame(source, result);
        assertThat(result.getClass() == Object[].class, is(true));
        assertArrayEquals(new Object[] { "a", null }, result);
        final Object[] objects = { "a" };
        assertNotSame(objects, ArrayUtil.toObjectArray(objects));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToList_ObjectArray() throws Exception {
        final String[] source = { "a", null };
        final List<String> list = ArrayUtil.toList(source);
        assertThat(list.getClass() == ArrayList.class, is(true));
        list.set(0, "b");
        list.add("c");
        assertThat(source[0], is("a"));
        assertThat(list.size(), is(3));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAdd_primitives() throws Exception {
        assertArrayEquals(new boolean[] { true, false }, ArrayUtil.add(new boolean[] { true }, false));
        assertArrayEquals(new byte[] { 1, 2 }, ArrayUtil.add(new byte[] { 1 }, (byte) 2));
        assertArrayEquals(new short[] { 1, 2 }, ArrayUtil.add(new short[] { 1 }, (short) 2));
        assertArrayEquals(new int[] { 2 }, ArrayUtil.add(new int[0], 2));
        assertArrayEquals(new long[] { 1L, 2L }, ArrayUtil.add(new long[] { 1L }, 2L));
        assertArrayEquals(new float[] { 1f, 2f }, ArrayUtil.add(new float[] { 1f }, 2f), 0f);
        assertArrayEquals(new double[] { 1d, 2d }, ArrayUtil.add(new double[] { 1d }, 2d), 0d);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddAll_primitives() throws Exception {
        assertArrayEquals(new boolean[] { true, false, true }, ArrayUtil.addAll(new boolean[] { true }, new boolean[] { false, true }));
        assertArrayEquals(new byte[] { 1, 2, 3 }, ArrayUtil.addAll(new byte[] { 1 }, new byte[] { 2, 3 }));
        assertArrayEquals(new short[] { 1, 2, 3 }, ArrayUtil.addAll(new short[] { 1 }, new short[] { 2, 3 }));
        assertArrayEquals(new int[] { 1, 2, 3 }, ArrayUtil.addAll(new int[] { 1 }, new int[] { 2, 3 }));
        assertArrayEquals(new long[] { 1L, 2L, 3L }, ArrayUtil.addAll(new long[] { 1L }, new long[] { 2L, 3L }));
        assertArrayEquals(new float[] { 1f, 2f, 3f }, ArrayUtil.addAll(new float[] { 1f }, new float[] { 2f, 3f }), 0f);
        assertArrayEquals(new double[] { 1d, 2d, 3d }, ArrayUtil.addAll(new double[] { 1d }, new double[] { 2d, 3d }), 0d);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, ArrayUtil.addAll(new char[] { 'a' }, new char[] { 'b', 'c' }));
    }

    /**
     * The new array has the runtime component type of the source array.
     *
     * @throws Exception
     */
    @Test
    public void testAddKeepsComponentType() throws Exception {
        final Object[] strings = new String[] { "a" };
        assertThat(ArrayUtil.add(strings, "b").getClass() == String[].class, is(true));
        assertThat(ArrayUtil.addAll(strings, new Object[] { "b" }).getClass() == String[].class, is(true));
        assertThat(ArrayUtil.remove(strings, "a").getClass() == String[].class, is(true));
        assertThrows(ArrayStoreException.class, () -> ArrayUtil.add(strings, Integer.valueOf(1)));
        assertThrows(ArrayStoreException.class, () -> ArrayUtil.addAll(strings, new Object[] { Integer.valueOf(1) }));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemoveOnlyElement() throws Exception {
        assertArrayEquals(new String[0], ArrayUtil.remove(new String[] { "a" }, "a"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIndexOf_NaN() throws Exception {
        assertThat(ArrayUtil.indexOf(new float[] { 1f, Float.NaN }, Float.NaN), is(1));
        assertThat(ArrayUtil.indexOf(new double[] { 1d, Double.NaN }, Double.NaN), is(1));
        assertThat(ArrayUtil.contains(new float[] { Float.NaN }, Float.NaN), is(true));
        assertThat(ArrayUtil.contains(new double[] { Double.NaN }, Double.NaN), is(true));
        assertThat(ArrayUtil.indexOf(new float[] { 1f }, Float.NaN), is(-1));
        assertThat(ArrayUtil.indexOf(new double[] { Double.NaN }, 1d), is(-1));
        assertThat(ArrayUtil.indexOf(new float[] { -0.0f }, 0.0f), is(0));
        assertThat(ArrayUtil.indexOf(new double[] { -0.0d }, 0.0d), is(0));
    }

}
