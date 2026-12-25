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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.UnsupportedEncodingException;

import org.junit.Test;

/**
 * Tests for {@link UnsupportedEncodingRuntimeException}.
 */
public class UnsupportedEncodingRuntimeExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void testMessageNamesTheCause() throws Exception {
        final UnsupportedEncodingException cause = new UnsupportedEncodingException();
        final UnsupportedEncodingRuntimeException e = new UnsupportedEncodingRuntimeException(cause);
        assertThat(e.getMessage(), is("[ECL0105]Rethrew java.io.UnsupportedEncodingException as a runtime exception."));
        assertThat(e.getCause(), is(sameInstance((Throwable) cause)));
    }

}
