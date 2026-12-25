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
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Method;

import org.junit.Test;

/**
 * Tests for {@link BeanMethodSetAccessibleFailureException}.
 */
public class BeanMethodSetAccessibleFailureExceptionTest {

    /**
     * @throws Exception
     */
    @Test
    public void testSerialization() throws Exception {
        final Method target = String.class.getDeclaredMethod("length");
        final BeanMethodSetAccessibleFailureException e =
                new BeanMethodSetAccessibleFailureException(String.class, target, new SecurityException("denied"));
        assertThat(e.getTargetMethod(), is(target));

        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(e);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            final BeanMethodSetAccessibleFailureException read = (BeanMethodSetAccessibleFailureException) ois.readObject();
            assertThat(read.getMessage(), is(e.getMessage()));
            assertThat(read.getArgs()[0], is((Object) target.toString()));
        }
    }

}
