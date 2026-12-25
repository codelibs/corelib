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
package org.codelibs.core.io;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import junit.framework.TestCase;

import org.codelibs.core.exception.ResourceNotFoundRuntimeException;

/**
 * @author higa
 *
 */
public class ResourceUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testGetResourcePath() throws Exception {
        assertEquals("1", "aaa/bbb.xml", ResourceUtil.getResourcePath("aaa/bbb.xml", "xml"));
        assertEquals("2", "aaa/bbb.xml", ResourceUtil.getResourcePath("aaa.bbb", "xml"));
        assertEquals("3", "org/codelibs/core/io/ResourceUtilTest.class", ResourceUtil.getResourcePath(getClass()));
    }

    /**
     * @throws Exception
     */
    public void testGetResource() throws Exception {
        assertNotNull(ResourceUtil.getResource("java/lang/String.class", "class"));
        assertNotNull(ResourceUtil.getResource("org/codelibs"));
        try {
            ResourceUtil.getResource("hoge", "xml");
            fail("2");
        } catch (final ResourceNotFoundRuntimeException e) {
            System.out.println(e);
            assertEquals("3", "hoge.xml", e.getPath());
        }
        System.out.println(ResourceUtil.getResource("."));
    }

    /**
     * @throws Exception
     */
    public void testGetResourceAsStreamNoException() throws Exception {
        assertNotNull(ResourceUtil.getResourceAsStreamNoException("java/lang/String.class", "class"));
        assertNull(ResourceUtil.getResourceAsStreamNoException("java/lang/String2.class", "class"));
    }

    /**
     * @throws Exception
     */
    public void testGetBuildDir() throws Exception {
        final File file = ResourceUtil.getBuildDir(getClass());
        System.out.println(file);
        final File file2 = ResourceUtil.getBuildDir("org/codelibs/core/io");
        assertEquals(file, file2);
        final File junitJar = ResourceUtil.getBuildDir(TestCase.class);
        assertTrue(junitJar.exists());
        final URL url = junitJar.toURI().toURL();
        try (URLClassLoader loader = new URLClassLoader(new URL[] { url }, null)) {
            assertNotNull(loader.findResource("junit/framework/TestCase.class"));
        }
    }

    /**
     * @throws Exception
     */
    public void testIsExist() throws Exception {
        assertEquals("1", true, ResourceUtil.isExist("CLMessages.properties"));
        assertEquals("2", false, ResourceUtil.isExist("hoge"));
    }

    /**
     * @throws Exception
     */
    public void testGetExtension() throws Exception {
        assertEquals("1", "xml", ResourceUtil.getExtension("aaa/bbb.xml"));
        assertEquals("2", null, ResourceUtil.getExtension("aaa"));
        assertEquals("3", null, ResourceUtil.getExtension("conf.d/hosts"));
        assertEquals("4", null, ResourceUtil.getExtension("conf.d\\hosts"));
        assertEquals("5", "bak", ResourceUtil.getExtension("conf.d/hosts.bak"));
        assertEquals("6", "hidden", ResourceUtil.getExtension(".hidden"));
    }

    /**
     * @throws Exception
     */
    public void testRemoteExtension() throws Exception {
        assertEquals("1", "aaa/bbb", ResourceUtil.removeExtension("aaa/bbb.xml"));
        assertEquals("2", "aaa/bbb", ResourceUtil.removeExtension("aaa/bbb"));
        assertEquals("3", "conf.d/hosts", ResourceUtil.removeExtension("conf.d/hosts"));
        assertEquals("4", "conf.d\\hosts", ResourceUtil.removeExtension("conf.d\\hosts"));
        assertEquals("5", "conf.d/hosts", ResourceUtil.removeExtension("conf.d/hosts.bak"));
    }

    /**
     * @throws Exception
     */
    public void testToExternalForm() throws Exception {
        final URL url = new File("/Program File").toURI().toURL();
        assertEquals("file:" + getRoot() + "Program File", ResourceUtil.toExternalForm(url));
    }

    /**
     * @throws Exception
     */
    public void testGetFileName() throws Exception {
        URL url = new File("/Program File").toURI().toURL();
        assertEquals(getRoot() + "Program File", ResourceUtil.getFileName(url));
        url = ResourceUtil.getResource("java/lang/String.class");
        assertNull(ResourceUtil.getFile(url));
    }

    /**
     * @throws Exception
     */
    public void testGetResourceNoException_NullPath() throws Exception {
        assertNull(ResourceUtil.getResourceNoException(null, null, getClass().getClassLoader()));
    }

    /**
     * Reading a resource must not leave its Jar file in the JDK cache, or a replaced Jar is not seen.
     *
     * @throws Exception
     */
    public void testGetResourceAsStreamNoException_ReplacedJar() throws Exception {
        final Path dir = Files.createTempDirectory("resourceutil");
        final Path jar = dir.resolve("r.jar");
        try {
            writeJar(jar, "v1");
            assertEquals("v1", readFromJar(jar));
            final Path next = dir.resolve("next.jar");
            writeJar(next, "v2");
            Files.move(next, jar, StandardCopyOption.REPLACE_EXISTING);
            assertEquals("v2", readFromJar(jar));
        } finally {
            Files.deleteIfExists(jar);
            Files.deleteIfExists(dir);
        }
    }

    private static void writeJar(final Path jar, final String content) throws IOException {
        try (JarOutputStream out = new JarOutputStream(new FileOutputStream(jar.toFile()))) {
            out.putNextEntry(new JarEntry("r.txt"));
            out.write(content.getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
        }
    }

    private static String readFromJar(final Path jar) throws IOException {
        final ClassLoader original = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(new URL[] { jar.toUri().toURL() }, null)) {
            Thread.currentThread().setContextClassLoader(loader);
            try (InputStream in = ResourceUtil.getResourceAsStreamNoException("r.txt")) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    private String getRoot() throws IOException {
        final String root = new File("/").getCanonicalPath().replace('\\', '/');
        if (root.startsWith("/")) {
            return root;
        }
        return "/" + root;
    }

}
