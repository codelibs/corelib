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
package org.codelibs.core.net;

import java.util.HashSet;
import java.util.Set;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class UuidUtilTest extends TestCase {

    /**
     * Test method for {@link org.codelibs.core.net.UuidUtil#create()}.
     */
    @SuppressWarnings("deprecation")
    public void testCreate() {
        final Set<String> ids = new HashSet<>();
        for (int i = 0; i < 100_000; i++) {
            final String uuid = UuidUtil.create();
            assertTrue(uuid, uuid.matches("[0-9a-f]{32}"));
            assertTrue(uuid, ids.add(uuid));
        }
    }
}
