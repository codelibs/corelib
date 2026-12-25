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

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import org.codelibs.core.exception.ClUnsupportedOperationException;
import org.junit.Test;

/**
 * @author koichik
 *
 */
public class MultiIteratorTest {

    /**
     *
     */
    @Test
    public void test() {
        final List<String> list1 = asList("Foo", "Bar");
        final List<String> list2 = asList("Baz");

        final Iterator<String> it = new MultiIterator<String>(list1.iterator(), list2.iterator());

        assertThat(it.hasNext(), is(true));
        assertThat(it.next(), is("Foo"));

        assertThat(it.hasNext(), is(true));
        assertThat(it.next(), is("Bar"));

        assertThat(it.hasNext(), is(true));
        assertThat(it.next(), is("Baz"));

        assertThat(it.hasNext(), is(not(true)));
    }

    /**
     * The {@link Iterable} of several {@link Iterable}s can be iterated more than once.
     */
    @Test
    public void testIterableOfIterables() {
        final List<String> list1 = new ArrayList<>(asList("Foo"));
        final List<String> list2 = asList("Baz");
        final List<String> empty = emptyList();
        final Iterable<String> iterable = MultiIterator.iterable(list1, empty, list2);
        // the sources are read when the iteration starts
        list1.add("Bar");
        assertThat(toList(iterable), is(asList("Foo", "Bar", "Baz")));
        assertThat(toList(iterable), is(asList("Foo", "Bar", "Baz")));
    }

    /**
     *
     */
    @Test
    public void testIterableOfNullElement() {
        final List<String> list = asList("Foo");
        assertThrows(NullPointerException.class, () -> MultiIterator.iterable(list, null));
    }

    /**
     *
     */
    @Test
    public void testIterableOfIterators() {
        final Iterable<String> iterable = MultiIterator.iterable(asList("Foo").iterator(), asList("Bar").iterator());
        assertThat(toList(iterable), is(asList("Foo", "Bar")));
    }

    /**
     *
     */
    @Test
    public void testEndAndRemove() {
        final Iterator<String> it = new MultiIterator<String>(Collections.<String> emptyIterator());
        assertThat(it.hasNext(), is(false));
        assertThrows(NoSuchElementException.class, () -> it.next());
        assertThrows(ClUnsupportedOperationException.class, () -> it.remove());
    }

    private static List<String> toList(final Iterable<String> iterable) {
        final List<String> result = new ArrayList<>();
        iterable.forEach(result::add);
        return result;
    }

}
