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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.Enumeration;
import java.util.NoSuchElementException;

import org.codelibs.core.exception.ClUnsupportedOperationException;
import org.junit.Test;

/**
 * @author wyukawa
 *
 */
@SuppressWarnings("deprecation")
public class EmptyIteratorTest {

    /**
     * Test method for {@link org.codelibs.core.collection.EmptyIterator#remove()}
     * .
     */
    @Test
    public void testRemove() {
        final EmptyIterator<String> emptyIterator = new EmptyIterator<String>();
        final ClUnsupportedOperationException e = assertThrows(ClUnsupportedOperationException.class, () -> emptyIterator.remove());
        assertThat(e.getMessage(), is("remove"));
    }

    /**
     * Test method for
     * {@link org.codelibs.core.collection.EmptyIterator#hasNext()}.
     */
    @Test
    public void testHasNext() {
        final EmptyIterator<String> emptyIterator = new EmptyIterator<String>();
        assertThat(emptyIterator.hasNext(), is(false));
    }

    /**
     * Test method for {@link org.codelibs.core.collection.EmptyIterator#next()}.
     */
    @Test
    public void testNext() {
        final EmptyIterator<String> emptyIterator = new EmptyIterator<String>();
        assertThrows(NoSuchElementException.class, () -> emptyIterator.next());
    }

    /**
     * Test method for {@link org.codelibs.core.collection.EmptyEnumeration#nextElement()}.
     */
    @Test
    public void testEmptyEnumeration() {
        final Enumeration<String> enumeration = new EmptyEnumeration<String>();
        assertThat(enumeration.hasMoreElements(), is(false));
        assertThrows(NoSuchElementException.class, () -> enumeration.nextElement());
    }

}
