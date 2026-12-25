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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import org.codelibs.core.io.SerializeUtil;
import org.junit.Test;

/**
 * @author higa
 */
public class CaseInsensitiveSetTest {

    /**
     * @throws Exception
     */
    @Test
    public void testContains() throws Exception {
        final Set<String> set = new CaseInsensitiveSet();
        set.add("one");
        assertThat(set.contains("ONE"), is(true));
    }

    /**
     * The set must survive serialization even though the backing map is {@code transient}.
     *
     * @throws Exception
     */
    @Test
    public void testSerialize() throws Exception {
        final CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("one");
        set.add("two");
        final CaseInsensitiveSet copy = (CaseInsensitiveSet) SerializeUtil.serialize(set);
        assertThat(copy.size(), is(2));
        assertThat(copy.contains("ONE"), is(true));
        assertThat(copy.contains("Two"), is(true));
        assertThat(copy.contains("three"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddAndRemove() throws Exception {
        final CaseInsensitiveSet set = new CaseInsensitiveSet();
        assertThat(set.add("one"), is(true));
        assertThat(set.add("ONE"), is(false));
        assertThat(set.size(), is(1));
        assertThat(set.remove("One"), is(true));
        assertThat(set.remove("One"), is(false));
        assertThat(set.isEmpty(), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCollectionConstructor() throws Exception {
        final CaseInsensitiveSet set = new CaseInsensitiveSet(List.of("One", "ONE", "two"));
        assertThat(set.size(), is(2));
        assertThat(set.contains("one"), is(true));
        assertThat(set.contains("TWO"), is(true));
    }

    /**
     * The result does not depend on which of the two collections is larger.
     *
     * @throws Exception
     */
    @Test
    public void testRemoveAll() throws Exception {
        final CaseInsensitiveSet single = new CaseInsensitiveSet(List.of("a"));
        assertThat(single.removeAll(List.of("A")), is(true));
        assertThat(single.isEmpty(), is(true));

        final CaseInsensitiveSet set = new CaseInsensitiveSet(List.of("a", "b"));
        assertThat(set.removeAll(List.of("A")), is(true));
        assertThat(set.toString(), is("[b]"));
        assertThat(set.removeAll(List.of("B", "x", "y")), is(true));
        assertThat(set.isEmpty(), is(true));

        final CaseInsensitiveSet self = new CaseInsensitiveSet(List.of("a", "b"));
        assertThat(self.removeAll(self), is(true));
        assertThat(self.isEmpty(), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRetainAll() throws Exception {
        final CaseInsensitiveSet set = new CaseInsensitiveSet(List.of("a", "b"));
        assertThat(set.retainAll(List.of("A")), is(true));
        assertThat(set.toString(), is("[a]"));
        assertThat(set.retainAll(set), is(false));
        assertThat(set.size(), is(1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIteratorOfEmptySet() throws Exception {
        assertThrows(NoSuchElementException.class, () -> new CaseInsensitiveSet().iterator().next());
    }

}
