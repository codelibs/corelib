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
package org.codelibs.core.jar;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.net.URL;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;

import junit.framework.TestCase;

import org.codelibs.core.exception.ClRuntimeException;

/**
 * @author koichik
 */
public class JarFileUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToJarFilePath() throws Exception {
        final File f = new File("/Program Files/foo.jar");
        final URL url = URI.create("jar:" + f.toURI().toURL() + "!/").toURL();
        final String root = new File("/").getCanonicalPath();
        assertEquals(root + "Program Files" + File.separator + "foo.jar", JarFileUtil.toJarFilePath(url));
    }

    /**
     * @throws Exception
     */
    public void testToJarFilePath_FileUrl() throws Exception {
        final File f = new File("/Program Files/foo+bar.jar");
        final String expected = new File(f.getPath()).getCanonicalPath();

        assertEquals(expected, JarFileUtil.toJarFilePath(f.toURI().toURL()));
        assertEquals(expected, JarFileUtil.toJarFilePath(URI.create("jar:" + f.toURI() + "!/").toURL()));
    }

    /**
     * @throws Exception
     */
    public void testToJarFile() throws Exception {
        final File jar = File.createTempFile("jarfileutil+", ".jar");
        try {
            try (JarOutputStream out = new JarOutputStream(new FileOutputStream(jar))) {
                out.putNextEntry(new JarEntry("a.txt"));
                out.closeEntry();
            }
            for (final URL url : new URL[] { jar.toURI().toURL(), URI.create("jar:" + jar.toURI() + "!/a.txt").toURL() }) {
                try (JarFile jarFile = JarFileUtil.toJarFile(url)) {
                    assertNotNull(jarFile.getEntry("a.txt"));
                }
            }
        } finally {
            jar.delete();
        }
    }

    /**
     * A JDK class is not in a Jar file.
     *
     * @throws Exception
     */
    public void testToJarFilePath_JrtUrl() throws Exception {
        final URL url = String.class.getResource("String.class");
        try {
            JarFileUtil.toJarFilePath(url);
            fail();
        } catch (final ClRuntimeException e) {
            assertEquals("ECL0091", e.getMessageCode());
        }
    }

}
