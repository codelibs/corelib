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

import java.io.File;
import java.net.URL;

import junit.framework.TestCase;

/**
 * @author taichi
 *
 */
// encode, decode and the URL constructor are deprecated
@SuppressWarnings("deprecation")
public class URLUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testEncode() throws Exception {
        assertEquals("Program+Files", URLUtil.encode("Program Files", "UTF-8"));
    }

    /**
     * @throws Exception
     */
    public void testDecode() throws Exception {
        assertEquals("Program Files", URLUtil.decode("Program+Files", "UTF-8"));
    }

    /**
     * @throws Exception
     */
    public void testToCanonicalProtocol() throws Exception {
        assertEquals("jar", URLUtil.toCanonicalProtocol("wsjar"));
        assertEquals("jar", URLUtil.toCanonicalProtocol("jar"));
        assertEquals("zip", URLUtil.toCanonicalProtocol("zip"));
        assertEquals("file", URLUtil.toCanonicalProtocol("file"));
    }

    /**
     * @throws Exception
     */
    public void testToFile() throws Exception {
        final File file = new File("Program Files/hoge.txt");
        final URL url = file.toURI().toURL();
        assertEquals(file.getAbsoluteFile(), URLUtil.toFile(url));
        assertEquals(file.getAbsoluteFile(), URLUtil.toFile(new URL("file:Program%20Files/hoge.txt")));
    }

    /**
     * A literal '+' in a file path must be preserved (not decoded to a space).
     *
     * @throws Exception
     */
    public void testToFileWithPlus() throws Exception {
        final File file = new File("my+project/hoge.txt");
        assertEquals(file.getAbsoluteFile(), URLUtil.toFile(new URL("file:my+project/hoge.txt")));
        // Encoded space (%20) must still decode to a space.
        assertEquals(new File("my project/hoge.txt").getAbsoluteFile(), URLUtil.toFile(new URL("file:my%20project/hoge.txt")));
    }

    /**
     * toFile() decodes the path as UTF-8.
     *
     * @throws Exception
     */
    public void testToFileWithNonAsciiName() throws Exception {
        assertEquals(new File("\u3042.txt").getAbsoluteFile(), URLUtil.toFile(new URL("file:%E3%81%82.txt")));
    }

    /**
     * create() accepts what URI rejects.
     *
     * @throws Exception
     */
    public void testCreateIsLenient() throws Exception {
        final URL url = URLUtil.create("jar:file:/tmp/a b.jar!/c/d.class");
        assertEquals("jar:file:/tmp/a b.jar!/c/d.class", url.toExternalForm());
        assertEquals("jar:file:/tmp/a b.jar!/c/e.class", URLUtil.create(url, "e.class").toExternalForm());
    }

}
