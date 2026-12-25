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
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.util.List;

import org.junit.Test;

/**
 * Tests for {@link ClSQLException}.
 */
public class ClSQLExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void testInitCauseWithoutCauseArgument() throws Exception {
        final Object[] args = asArray("x");
        final List<ClSQLException> exceptions = List.of(new ClSQLException("ECL0001", args), new ClSQLException("ECL0001", args, "s"),
                new ClSQLException("ECL0001", args, "s", 1), new ClSQLException("ECL0001", args, "s", 1, "select 1"));
        for (final ClSQLException e : exceptions) {
            final IOException cause = new IOException("x");
            assertThat(e.initCause(cause).getCause(), is(sameInstance((Throwable) cause)));
        }
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAccessors() throws Exception {
        final ClSQLException e = new ClSQLException("ECL0001", asArray("x"), "s", 1, "select 1");
        assertThat(e.getMessage(), is("[ECL0001]x not found"));
        assertThat(e.getMessageCode(), is("ECL0001"));
        assertThat(e.getSQLState(), is("s"));
        assertThat(e.getErrorCode(), is(1));
        assertThat(e.getSql(), is("select 1"));
        assertThat(e.getCause(), is(nullValue()));
    }

}
