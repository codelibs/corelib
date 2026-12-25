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

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.util.Date;

import org.junit.Test;

/**
 * @author higa
 */
public class ConverterRuntimeExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
        final ConverterRuntimeException e = new ConverterRuntimeException("hoge", "xxx", new RuntimeException("cause"));
        assertThat(e.getMessage(),
                is("[ECL0097]Value(xxx) of property(hoge) can not be converted. because java.lang.RuntimeException: cause."));
        assertThat(e.getPropertyName(), is("hoge"));
        assertThat(e.getValue(), is((Object) "xxx"));
        assertThat(e.getCause().getMessage(), is("cause"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNumberIsNotRounded() throws Exception {
        final ConverterRuntimeException e = new ConverterRuntimeException("p", 0.0001, new RuntimeException("cause"));
        assertThat(e.getMessage(),
                is("[ECL0097]Value(1.0E-4) of property(p) can not be converted. because java.lang.RuntimeException: cause."));
        assertThat(e.getValue(), is((Object) 0.0001));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNumberIsNotGrouped() throws Exception {
        final ConverterRuntimeException e = new ConverterRuntimeException("p", 1234567L, new RuntimeException("cause"));
        assertThat(e.getMessage(),
                is("[ECL0097]Value(1234567) of property(p) can not be converted. because java.lang.RuntimeException: cause."));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testDateKeepsSeconds() throws Exception {
        final Date value = new Date(1234L);
        final ConverterRuntimeException e = new ConverterRuntimeException("p", value, new RuntimeException("cause"));
        assertThat(e.getMessage(), containsString("Value(" + value + ")"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testValueWhoseToStringThrows() throws Exception {
        final Object value = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("broken toString");
            }
        };
        final IOException cause = new IOException("real");

        final ConverterRuntimeException e = new ConverterRuntimeException("p", value, cause);

        assertThat(e.getCause(), is(sameInstance((Throwable) cause)));
        assertThat(e.getMessage(), containsString(value.getClass().getName()));
    }

}
