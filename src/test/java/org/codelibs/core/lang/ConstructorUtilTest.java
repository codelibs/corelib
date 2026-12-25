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
package org.codelibs.core.lang;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.lang.reflect.Constructor;

import org.codelibs.core.exception.IllegalAccessRuntimeException;
import org.codelibs.core.exception.InstantiationRuntimeException;
import org.codelibs.core.exception.InvocationTargetRuntimeException;
import org.junit.Test;

/**
 * Tests for {@link ConstructorUtil}.
 */
public class ConstructorUtilTest {

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance() throws Exception {
        final Constructor<String> constructor = String.class.getConstructor(String.class);
        assertThat(ConstructorUtil.newInstance(constructor, "abc"), is("abc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance_abstract() throws Exception {
        final Constructor<AbstractTarget> constructor = AbstractTarget.class.getConstructor();
        assertThrows(InstantiationRuntimeException.class, () -> ConstructorUtil.newInstance(constructor));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance_private() throws Exception {
        final Constructor<PrivateTarget> constructor = PrivateTarget.class.getDeclaredConstructor();
        assertThrows(IllegalAccessRuntimeException.class, () -> ConstructorUtil.newInstance(constructor));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance_throwingConstructor() throws Exception {
        final Constructor<ThrowingTarget> constructor = ThrowingTarget.class.getConstructor();
        assertThrows(InvocationTargetRuntimeException.class, () -> ConstructorUtil.newInstance(constructor));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance_wrongArguments() throws Exception {
        final Constructor<String> constructor = String.class.getConstructor(String.class);
        assertThrows(IllegalArgumentException.class, () -> ConstructorUtil.newInstance(constructor, "a", "b"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIsPublic() throws Exception {
        assertThat(ConstructorUtil.isPublic(String.class.getConstructor()), is(true));
        assertThat(ConstructorUtil.isPublic(PrivateTarget.class.getDeclaredConstructor()), is(false));
    }

    /** Cannot be instantiated. */
    public abstract static class AbstractTarget {
        /** For reflection. */
        public AbstractTarget() {
        }
    }

    /** Has only a private constructor. */
    public static class PrivateTarget {
        private PrivateTarget() {
        }
    }

    /** The constructor always throws. */
    public static class ThrowingTarget {
        /** Always throws. */
        public ThrowingTarget() {
            throw new IllegalStateException("boom");
        }
    }

}
