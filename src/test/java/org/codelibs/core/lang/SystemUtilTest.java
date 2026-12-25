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
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

import org.junit.Test;

/**
 * @author higa
 *
 */
public class SystemUtilTest {

    private static final String MISSING = "org.codelibs.core.lang.SystemUtilTest.missing";

    /**
     * @throws Exception
     */
    @Test
    @SuppressWarnings("deprecation")
    public void testConstants() throws Exception {
        assertThat(SystemUtil.FILE_ENCODING, is(System.getProperty("file.encoding")));
        assertThat(SystemUtil.LINE_SEPARATOR, is(System.lineSeparator()));
        assertThat(SystemUtil.PATH_SEPARATOR, is(System.getProperty("path.separator")));
        assertThat(SystemUtil.OS_NAME, is(System.getProperty("os.name")));
        assertThat(SystemUtil.JAVA_IO_TMPDIR, is(System.getProperty("java.io.tmpdir")));
        assertThat(SystemUtil.USER_DIR, is(System.getProperty("user.dir")));
        assertThat(SystemUtil.USER_HOME, is(System.getProperty("user.home")));
    }

    /**
     *
     */
    @Test
    public void testGetProperty() {
        assertThat(SystemUtil.getProperty("os.name"), is(System.getProperty("os.name")));
        assertThat(SystemUtil.getProperty(MISSING), is(nullValue()));
        assertThat(SystemUtil.getProperty(MISSING, "default"), is("default"));
        assertThat(SystemUtil.getProperty("os.name", "default"), is(System.getProperty("os.name")));
    }

    /**
     *
     */
    @Test
    public void testGetEnv() {
        assertThat(SystemUtil.getEnv(MISSING), is(nullValue()));
        assertThat(SystemUtil.getEnv(MISSING, "default"), is("default"));
        assertThat(SystemUtil.getEnv(MISSING, null), is(nullValue()));
        for (final Map.Entry<String, String> entry : System.getenv().entrySet()) {
            assertThat(SystemUtil.getEnv(entry.getKey()), is(entry.getValue()));
            assertThat(SystemUtil.getEnv(entry.getKey(), "default"), is(entry.getValue()));
        }
    }

    /**
     *
     */
    @Test
    public void testSetTimeProvider() {
        try {
            SystemUtil.setTimeProvider(() -> 123L);
            assertThat(SystemUtil.currentTimeMillis(), is(123L));
        } finally {
            SystemUtil.setTimeProvider(null);
        }
        final long before = System.currentTimeMillis();
        final long now = SystemUtil.currentTimeMillis();
        assertThat(before <= now && now <= System.currentTimeMillis(), is(true));
    }

}
