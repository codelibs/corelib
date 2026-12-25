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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeNoException;

import java.io.File;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipInputStream;

import junit.framework.TestCase;

import org.codelibs.core.jar.JarFileUtil;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author taedium
 */
public class ResourceTraversalTest {

    private static int count = 0;

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        count = 0;
    }

    /**
     * @throws Exception
     */
    @Test
    public void testForEachFile() throws Exception {
        final File rootDir = ResourceUtil.getBuildDir(getClass());
        final String path = ResourceUtil.getResourcePath(getClass());
        final int pos = path.lastIndexOf("/");
        final String baseDirectory = path.substring(0, pos);
        ResourceTraversalUtil.forEach(rootDir, baseDirectory, (ResourceHandler) (path1, is) -> {
            try {
                if (count < 10) {
                    System.out.println(path1);
                }
                assertThat(path1, path1.startsWith(baseDirectory + "/"), is(true));
                assertThat(is, is(notNullValue()));
                count++;
            } finally {
                CloseableUtil.close(is);
            }
        });
        assertTrue(count > 0);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testForEachJarFile() throws Exception {
        final String classFilePath = TestCase.class.getName().replace('.', '/') + ".class";
        final URL classURL = ResourceUtil.getResource(classFilePath);
        final JarURLConnection con = (JarURLConnection) classURL.openConnection();
        ResourceTraversalUtil.forEach(con.getJarFile(), (ResourceHandler) (path, is) -> {
            try {
                if (count < 10) {
                    System.out.println(path);
                }
                System.out.println(path);
                assertThat(path, is(notNullValue()));
                assertThat(path, path.startsWith("junit") || path.startsWith("org/junit") || path.startsWith("org/hamcrest")
                        || path.startsWith("META-INF/") || path.equals("LICENSE-junit.txt"), is(true));
                assertThat(is, is(notNullValue()));
                count++;
            } finally {
                CloseableUtil.close(is);
            }
        });
        assertTrue(count > 0);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testForEachJarFile_withPrefix() throws Exception {
        final String classFilePath = TestCase.class.getName().replace('.', '/') + ".class";
        final URL classURL = ResourceUtil.getResource(classFilePath);
        final JarURLConnection con = (JarURLConnection) classURL.openConnection();
        ResourceTraversalUtil.forEach(con.getJarFile(), "junit/", (ResourceHandler) (path, is) -> {
            try {
                if (count < 10) {
                    System.out.println(path);
                }
                assertThat(path.startsWith("junit"), is(not(true)));
                assertThat(path, is(notNullValue()));
                assertThat(is, is(notNullValue()));
                count++;
            } finally {
                CloseableUtil.close(is);
            }
        });
        assertTrue(count > 0);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testForEachZipInputStream() throws Exception {
        final String classFilePath = TestCase.class.getName().replace('.', '/') + ".class";
        final URL classURL = ResourceUtil.getResource(classFilePath);
        final URL jarURL = new File(JarFileUtil.toJarFilePath(classURL)).toURI().toURL();
        try (ZipInputStream zis = new ZipInputStream(jarURL.openStream())) {
            ResourceTraversalUtil.forEach(zis, (ResourceHandler) (path, is) -> {
                try {
                    if (count < 10) {
                        System.out.println(path);
                    }
                    assertThat(path, is(notNullValue()));
                    assertThat(path, path.startsWith("junit") || path.startsWith("org/junit") || path.startsWith("org/hamcrest")
                            || path.startsWith("META-INF/") || path.equals("LICENSE-junit.txt"), is(true));
                    assertThat(is, is(notNullValue()));
                    count++;
                } finally {
                    CloseableUtil.close(is);
                }
            });
        }
        assertTrue(count > 0);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testForEachZipInputStream_withPrefix() throws Exception {
        final String classFilePath = TestCase.class.getName().replace('.', '/') + ".class";
        final URL classURL = ResourceUtil.getResource(classFilePath);
        final URL jarURL = new File(JarFileUtil.toJarFilePath(classURL)).toURI().toURL();
        try (ZipInputStream zis = new ZipInputStream(jarURL.openStream())) {
            ResourceTraversalUtil.forEach(zis, "junit/", (ResourceHandler) (path, is) -> {
                try {
                    if (count < 10) {
                        System.out.println(path);
                    }
                    assertThat(path.startsWith("junit"), is(not(true)));
                    assertThat(path, is(notNullValue()));
                    assertThat(is, is(notNullValue()));
                    count++;
                } finally {
                    CloseableUtil.close(is);
                }
            });
        }
        assertTrue(count > 0);
    }

    /**
     * A linked file is reported under its own name in the tree, wherever it points to.
     *
     * @throws Exception
     */
    @Test
    public void testForEachFile_LinkedFile() throws Exception {
        final Path root = tempFolder.newFolder("root").toPath();
        final Path sub = Files.createDirectory(root.resolve("sub"));
        final Path longer = Files.createFile(tempFolder.getRoot().toPath().resolve("outside-file-with-a-longer-name.txt"));
        createLink(sub.resolve("long.txt"), longer);
        createLink(sub.resolve("short.txt"), Files.createFile(tempFolder.getRoot().toPath().resolve("a")));

        assertThat(resourcePaths(root), is(List.of("sub/long.txt", "sub/short.txt")));
    }

    /**
     * A link pointing back to a parent directory is not followed again.
     *
     * @throws Exception
     */
    @Test
    public void testForEachFile_LinkLoop() throws Exception {
        final Path root = tempFolder.newFolder("root").toPath();
        final Path sub = Files.createDirectory(root.resolve("sub"));
        Files.createFile(sub.resolve("a.txt"));
        createLink(sub.resolve("loop"), root);

        assertThat(resourcePaths(root), is(List.of("sub/a.txt")));
    }

    private static List<String> resourcePaths(final Path root) {
        final List<String> paths = new ArrayList<>();
        ResourceTraversalUtil.forEach(root.toFile(), (ResourceHandler) (path, is) -> paths.add(path));
        Collections.sort(paths);
        return paths;
    }

    private static void createLink(final Path link, final Path target) {
        try {
            Files.createSymbolicLink(link, target);
        } catch (final UnsupportedOperationException | IOException e) {
            assumeNoException(e); // for example Windows without the privilege
        }
    }

}
