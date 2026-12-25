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
package org.codelibs.core.naming;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.codelibs.core.exception.EmptyArgumentException;
import org.codelibs.core.exception.NamingRuntimeException;
import org.codelibs.core.exception.NullArgumentException;
import org.junit.Test;

/**
 * Tests for {@link InitialContextUtil}.
 */
public class InitialContextUtilTest {

    /**
     * @throws Exception
     */
    @Test
    public void testCreate() throws Exception {
        assertNotNull(InitialContextUtil.create());
        assertNotNull(InitialContextUtil.create(null));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCreate_failure() throws Exception {
        final Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "no.such.ContextFactory");

        final NamingRuntimeException e = assertThrows(NamingRuntimeException.class, () -> InitialContextUtil.create(env));
        assertTrue(e.getCause() instanceof NamingException);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLookup_failure() throws Exception {
        final InitialContext ctx = InitialContextUtil.create();

        final NamingRuntimeException e = assertThrows(NamingRuntimeException.class, () -> InitialContextUtil.lookup(ctx, "noSuchName"));
        assertTrue(e.getCause() instanceof NamingException);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLookup_invalidArgument() throws Exception {
        final InitialContext ctx = InitialContextUtil.create();

        assertThrows(NullArgumentException.class, () -> InitialContextUtil.lookup(null, "name"));
        assertThrows(EmptyArgumentException.class, () -> InitialContextUtil.lookup(ctx, null));
        assertThrows(EmptyArgumentException.class, () -> InitialContextUtil.lookup(ctx, ""));
    }

}
