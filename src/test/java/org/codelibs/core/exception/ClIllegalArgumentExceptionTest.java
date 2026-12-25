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
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.io.IOException;

import org.codelibs.core.beans.PropertyDesc;
import org.codelibs.core.beans.factory.BeanDescFactory;
import org.junit.Test;

/**
 * Tests for {@link ClIllegalArgumentException} and its subclasses.
 */
public class ClIllegalArgumentExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void testInitCauseWithoutCauseArgument() throws Exception {
        assertInitCause(new ClIllegalArgumentException("hoge", "ECL0008", asArray("hoge")));
        assertInitCause(new EmptyArgumentException("hoge", "ECL0010", asArray("hoge")));
        assertInitCause(new NullArgumentException("hoge"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCauseArgument() throws Exception {
        final IOException cause = new IOException("x");
        assertThat(new ClIllegalArgumentException("hoge", "ECL0008", asArray("hoge"), cause).getCause(),
                is(sameInstance((Throwable) cause)));
        final ClIllegalArgumentException e = new EmptyArgumentException("hoge", "ECL0010", asArray("hoge"), null);
        assertThat(e.getCause(), is(nullValue()));
        assertThrows(IllegalStateException.class, () -> e.initCause(cause));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testExceptionThrownBySetterIsInTheCauseChain() throws Exception {
        final PropertyDesc propertyDesc = BeanDescFactory.getBeanDesc(ThrowingBean.class).getPropertyDesc("value");

        final IllegalPropertyRuntimeException e =
                assertThrows(IllegalPropertyRuntimeException.class, () -> propertyDesc.setValue(new ThrowingBean(), "x"));

        Throwable t = e;
        while (t != null && !"root cause in setter".equals(t.getMessage())) {
            t = t.getCause();
        }
        assertThat(t, is(notNullValue()));
    }

    private static void assertInitCause(final ClIllegalArgumentException e) {
        final IOException cause = new IOException("x");
        assertThat(e.getArgName(), is("hoge"));
        assertThat(e.initCause(cause).getCause(), is(sameInstance((Throwable) cause)));
    }

    /**
     * A bean whose setter always fails.
     */
    public static class ThrowingBean {

        /**
         * @param value ignored
         */
        public void setValue(final String value) {
            throw new IllegalStateException("root cause in setter");
        }
    }

}
