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

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.util.AbstractMap.SimpleEntry;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import org.codelibs.core.exception.ClIllegalStateException;
import org.codelibs.core.exception.ClIndexOutOfBoundsException;
import org.codelibs.core.io.SerializeUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 *
 */
public class ArrayMapTest {

    ArrayMap<String, String> map;

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        map = new ArrayMap<String, String>();
        map.put(null, null);
        map.put("1", "test");
        map.put("2", "test2");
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
    public void testSize() throws Exception {
        assertThat(map.size(), equalTo(3));
        map.put("3", "test3");
        assertThat(map.size(), equalTo(4));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIsEmpty() throws Exception {
        assertThat(map.isEmpty(), is(not(true)));
        map.clear();
        assertThat(map.isEmpty(), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testContainsValue() throws Exception {
        assertThat(map.containsValue("test2"), is(true));
        assertThat(map.containsValue("test3"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testContainsKey() throws Exception {
        assertThat(map.containsKey("2"), is(true));
        assertThat(map.containsKey("3"), is(not(true)));
        map.put("3", null);
        assertThat(map.containsKey("3"), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIndexOf() throws Exception {
        assertThat(map.indexOf("test"), is(1));
        assertThat(map.indexOf(null), is(0));
        assertThat(map.indexOf("test3"), is(-1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGet() throws Exception {
        assertThat(map.get("1"), is("test"));
        assertThat(map.get(null), is(nullValue()));
        assertThat(map.get("test3"), is(nullValue()));
        assertThat(map.getAt(0), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testPut() throws Exception {
        assertThat(map.put("1", "test3"), is("test"));
        assertThat(map.get("1"), is("test3"));
        assertThat(map.getAt(1), is("test3"));
        map.put(null, "test4");
        map.put(null, "test5");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemove() throws Exception {
        assertThat(map.remove("1"), is("test"));
        assertThat(map.size(), is(2));
        assertThat(map.remove("dummy"), is(nullValue()));
        assertThat(map.removeAt(0), is(nullValue()));
        assertThat(map.size(), is(1));
        assertThat(map.containsKey(null), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemove2() throws Exception {
        Map<String, String> m = new ArrayMap<String, String>();
        m.put("1", "d");
        m.remove("1");
        assertThat(m.containsKey("1"), is(not(true)));
        m.put("1", "d");
        m.remove("1");
        assertThat(m.containsKey("1"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemove3() throws Exception {
        Map<MyKey, String> m = new ArrayMap<MyKey, String>();
        m.put(new MyKey("1"), "d");
        m.put(new MyKey("2"), "d");
        m.remove(new MyKey("1"));
        assertThat(m.containsKey(new MyKey("1")), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRemove4() throws Exception {
        ArrayMap<String, String> m = new ArrayMap<String, String>();
        m.put("1", "d");
        m.put("2", "d");
        System.out.println("remove before:" + m);
        m.remove("2");
        System.out.println("remove after:" + m);
        assertThat(m.containsKey("2"), is(not(true)));
        assertThat(m.containsKey("1"), is(true));
        assertThat(m.get("1"), is("d"));
        assertThat(m.get("2"), is(nullValue()));
        assertThat(m.getAt(0), is("d"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testPutAll() throws Exception {
        Map<String, String> m = new HashMap<String, String>();
        m.put("3", "test3");
        m.put("4", "test4");
        map.putAll(m);
        assertThat(map.get("3"), is("test3"));
        assertThat(map.get("4"), is("test4"));
        assertThat(map.size(), is(5));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testEqaulas() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, String> copy = (ArrayMap<String, String>) map.clone();
        assertThat(map.equals(copy), is(true));
        assertThat(map.equals(null), is(not(true)));
        map.put("3", "test3");
        assertThat(map.equals(copy), is(not(true)));
    }

    /**
     * Verifies that {@link ArrayMap#clone()} produces an independent copy whose hash
     * buckets resolve correctly and whose entries are not shared with the original.
     *
     * @throws Exception
     */
    @Test
    public void testClone() throws Exception {
        @SuppressWarnings("unchecked")
        final ArrayMap<String, String> copy = (ArrayMap<String, String>) map.clone();
        assertThat(copy.size(), is(3));
        // Keys must resolve through the rebuilt bucket table, not a truncated one.
        assertThat(copy.get(null), is(nullValue()));
        assertThat(copy.get("1"), is("test"));
        assertThat(copy.get("2"), is("test2"));
        // Insertion order must be preserved.
        assertThat(copy.getAt(0), is(nullValue()));
        assertThat(copy.getAt(1), is("test"));
        assertThat(copy.getAt(2), is("test2"));
        // put on the clone must not throw and must not modify the original.
        copy.put("3", "test3");
        copy.put("4", "test4");
        assertThat(copy.get("3"), is("test3"));
        assertThat(copy.get("4"), is("test4"));
        assertThat(map.containsKey("3"), is(not(true)));
        assertThat(map.size(), is(3));
        // remove on the clone must not corrupt the original's entries.
        assertThat(copy.remove("1"), is("test"));
        assertThat(copy.containsKey("1"), is(not(true)));
        assertThat(map.get("1"), is("test"));
        assertThat(map.containsKey("1"), is(true));
    }

    /**
     * The cached entry set view belongs to the original and must not be shared with the clone.
     *
     * @throws Exception
     */
    @Test
    public void testCloneDoesNotShareViews() throws Exception {
        assertThat(map.entrySet().size(), is(3));
        assertThat(map.keySet().size(), is(3));
        @SuppressWarnings("unchecked")
        final ArrayMap<String, String> copy = (ArrayMap<String, String>) map.clone();
        copy.put("3", "test3");
        assertThat(copy.entrySet().size(), is(4));
        assertThat(copy.keySet().contains("3"), is(true));
        assertThat(map.entrySet().size(), is(3));
        assertThat(map.keySet().contains("3"), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testToString() throws Exception {
        assertThat(map.toString(), is("{null=null, 1=test, 2=test2}"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testClear() throws Exception {
        map.clear();
        assertThat(map.size(), is(0));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testEntrySet() throws Exception {
        Iterator<Map.Entry<String, String>> i = map.entrySet().iterator();
        assertThat(i.next().getKey(), is(nullValue()));
        assertThat(i.next().getKey(), is("1"));
        assertThat(i.next().getKey(), is("2"));
    }

    /**
     * Test method for the {@code remove()} of the iterator before {@code next()}.
     */
    @Test
    public void testArrayIteratorRemoveException() {
        final ArrayMap<String, String> m = new ArrayMap<String, String>();
        final Iterator<Map.Entry<String, String>> i = m.entrySet().iterator();
        final ClIllegalStateException e = assertThrows(ClIllegalStateException.class, () -> i.remove());
        assertThat(e.getMessage(), is("last == -1"));
    }

    /**
     *
     */
    @Test
    public void testArrayMapIteratorNextException() {
        final ArrayMap<String, String> m = new ArrayMap<String, String>();
        final Iterator<Map.Entry<String, String>> i = m.entrySet().iterator();
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, () -> i.next());
        assertThat(e.getMessage(), is("current=0"));
        assertThat(i.hasNext(), is(false));
    }

    /**
     *
     */
    @Test
    public void testIteratorExhausted() {
        final Iterator<String> i = map.keySet().iterator();
        i.next();
        i.next();
        i.next();
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, () -> i.next());
        assertThat(e.getMessage(), is("current=3"));
        assertThat(i.hasNext(), is(false));
    }

    /**
     * An iterator at the end stays at the end when the map shrinks.
     */
    @Test
    public void testIteratorAtEndAfterRemoval() {
        final Iterator<Map.Entry<String, String>> i = map.entrySet().iterator();
        i.next();
        i.next();
        i.next();
        map.remove("1");
        assertThat(i.hasNext(), is(false));
        assertThrows(NoSuchElementException.class, () -> i.next());
    }

    /**
     *
     */
    @Test
    public void testIteratorRemove() {
        final Iterator<String> i = map.keySet().iterator();
        i.next();
        assertThat(i.next(), is("1"));
        i.remove();
        assertThat(i.next(), is("2"));
        assertThat(i.hasNext(), is(false));
        assertThat(map.toString(), is("{null=null, 2=test2}"));
    }

    /**
     *
     */
    @Test
    public void testArrayMapGetEntryException() {
        final ArrayMap<String, String> m = new ArrayMap<String, String>(1);
        final ClIndexOutOfBoundsException e = assertThrows(ClIndexOutOfBoundsException.class, () -> m.getEntryAt(1));
        assertThat(e.getMessage(), is("Index:1, Size:0"));
    }

    /**
     *
     */
    @Test
    public void testIndexAccess() {
        assertThat(map.getKeyAt(1), is("1"));
        assertThat(map.getAt(2), is("test2"));
        assertThat(map.getEntryAt(2).getKey(), is("2"));
        map.setAt(1, "changed");
        assertThat(map.get("1"), is("changed"));
        assertThrows(ClIndexOutOfBoundsException.class, () -> map.getEntryAt(-1));
        assertThrows(ClIndexOutOfBoundsException.class, () -> map.getKeyAt(-1));
        assertThrows(ClIndexOutOfBoundsException.class, () -> map.getAt(3));
        assertThrows(ClIndexOutOfBoundsException.class, () -> map.setAt(-1, "x"));
    }

    /**
     *
     */
    @Test
    public void testRemoveAt() {
        assertThat(map.removeAt(1), is("test"));
        assertThat(map.size(), is(2));
        assertThat(map.containsKey("1"), is(false));
        assertThat(map.getKeyAt(1), is("2"));
    }

    /**
     * An invalid index is rejected and leaves the map untouched.
     */
    @Test
    public void testRemoveAtOutOfBounds() {
        for (final int index : new int[] { -1, 3, 5 }) {
            final ClIndexOutOfBoundsException e = assertThrows(ClIndexOutOfBoundsException.class, () -> map.removeAt(index));
            assertThat(e.getMessage(), is("Index:" + index + ", Size:3"));
        }
        assertThat(map.size(), is(3));
        assertThat(map.indexOf("test2"), is(2));
        map.put("3", "test3");
        assertThat(map.toString(), is("{null=null, 1=test, 2=test2, 3=test3}"));
        final ArrayMap<String, String> empty = new ArrayMap<String, String>();
        assertThrows(ClIndexOutOfBoundsException.class, () -> empty.removeAt(0));
        assertThat(empty.size(), is(0));
    }

    /**
     *
     */
    @Test
    public void testToArray() {
        assertArrayEquals(new Object[] { null, "test", "test2" }, map.toArray());
    }

    /**
     *
     */
    @Test
    public void testToArrayWithPrototype() {
        final String[] larger = { "a", "b", "c", "d", "e" };
        assertThat(map.toArray(larger), is(sameInstance(larger)));
        assertArrayEquals(new String[] { null, "test", "test2", null, "e" }, larger);

        final String[] equal = new String[3];
        assertSame(equal, map.toArray(equal));
        assertArrayEquals(new String[] { null, "test", "test2" }, equal);

        assertArrayEquals(new String[] { null, "test", "test2" }, map.toArray(new String[0]));
    }

    /**
     *
     */
    @Test
    public void testEntrySetContains() {
        assertThat(map.entrySet().contains(new SimpleEntry<>("1", "test")), is(true));
        assertThat(map.entrySet().contains(new SimpleEntry<>(null, null)), is(true));
        assertThat(map.entrySet().contains(map.getEntryAt(2)), is(true));
        assertThat(map.entrySet().contains(new SimpleEntry<>("1", "other")), is(false));
        assertThat(map.entrySet().contains(new SimpleEntry<>("9", null)), is(false));
        assertThat(map.entrySet().contains("1"), is(false));
        assertThat(map.entrySet().contains(null), is(false));
    }

    /**
     *
     */
    @Test
    public void testEntrySetRemove() {
        assertThat(map.entrySet().remove(new SimpleEntry<>("1", "other")), is(false));
        assertThat(map.size(), is(3));
        assertThat(map.entrySet().remove(new SimpleEntry<>("1", "test")), is(true));
        assertThat(map.containsKey("1"), is(false));
        // removing a mapping whose value is null is reported as a change
        assertThat(map.entrySet().remove(new SimpleEntry<>(null, null)), is(true));
        assertThat(map.toString(), is("{2=test2}"));
    }

    /**
     * {@link Map#equals(Object)} and {@link Map#hashCode()} hold between an {@link ArrayMap} and any other map.
     */
    @Test
    public void testEqualsAndHashCodeFollowMapContract() {
        final Map<String, String> hashMap = new HashMap<String, String>();
        hashMap.put(null, null);
        hashMap.put("1", "test");
        hashMap.put("2", "test2");
        assertThat(map.equals(hashMap), is(true));
        assertThat(hashMap.equals(map), is(true));
        assertThat(map.hashCode(), is(hashMap.hashCode()));

        final ArrayMap<String, String> reordered = new ArrayMap<String, String>();
        reordered.put("2", "test2");
        reordered.put("1", "test");
        reordered.put(null, null);
        assertThat(map.equals(reordered), is(true));
        assertThat(map.hashCode(), is(reordered.hashCode()));

        reordered.put("1", "other");
        assertThat(map.equals(reordered), is(false));
    }

    /**
     *
     */
    @Test
    public void testEntryEqualsAndHashCode() {
        final Map.Entry<String, String> entry = map.getEntryAt(1);
        final Map.Entry<String, String> other = new SimpleEntry<>("1", "test");
        assertThat(entry.equals(other), is(true));
        assertThat(other.equals(entry), is(true));
        assertThat(entry.hashCode(), is(other.hashCode()));
        assertThat(entry.equals(new SimpleEntry<>("1", "other")), is(false));
        assertThat(entry.equals("1"), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSerialize() throws Exception {
        @SuppressWarnings("unchecked")
        ArrayMap<String, String> copy = (ArrayMap<String, String>) SerializeUtil.serialize(map);
        assertThat(copy.getAt(0), is(nullValue()));
        assertThat(copy.getAt(1), is("test"));
        assertThat(copy.getAt(2), is("test2"));
        assertThat(map.equals(copy), is(true));
    }

    private static class MyKey {
        Object _key;

        MyKey(Object key) {
            _key = key;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (o == null || !(o instanceof MyKey)) {
                return false;
            }
            return _key.equals(((MyKey) o)._key);
        }
    }

}
