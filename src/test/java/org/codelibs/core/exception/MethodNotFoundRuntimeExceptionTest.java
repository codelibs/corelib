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
package org.codelibs.core.exception;

import static org.codelibs.core.collection.ArrayUtil.asArray;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import org.codelibs.core.beans.BeanDesc;
import org.codelibs.core.beans.factory.BeanDescFactory;
import org.junit.Test;

/**
 * Tests for {@link MethodNotFoundRuntimeException}.
 */
public class MethodNotFoundRuntimeExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void testNullArgument() throws Exception {
        final MethodNotFoundRuntimeException e = new MethodNotFoundRuntimeException(String.class, "two", new Object[] { null, "a" });
        assertThat(e.getMessage(), is("[ECL0049]The method(two(null, java.lang.String)) of java.lang.String not found"));
        assertThat(e.getMethodArgClasses()[0], is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetSuitableMethodDescWithNullArgument() throws Exception {
        final BeanDesc beanDesc = BeanDescFactory.getBeanDesc(Methods.class);
        assertThrows(MethodNotFoundRuntimeException.class, () -> beanDesc.getSuitableMethodDesc("two", asArray((Object) null)));
    }

    /**
     * A bean with a method that takes two arguments.
     */
    public static class Methods {

        /**
         * @param a ignored
         * @param b ignored
         */
        public void two(final String a, final String b) {
        }
    }

}
