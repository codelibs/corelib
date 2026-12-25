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
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipInputStream;

import junit.framework.TestCase;

import org.codelibs.core.jar.JarFileUtil;
import org.codelibs.core.lang.ClassUtil;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author taedium
 */
public class ClassTraversalTest {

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
    public void testForEachJarFile() throws Exception {
        final String classFilePath = TestCase.class.getName().replace('.', '/') + ".class";
        final URL classURL = ResourceUtil.getResource(classFilePath);
        final JarURLConnection con = (JarURLConnection) classURL.openConnection();
        ClassTraversalUtil.forEach(con.getJarFile(), (ClassHandler) (packageName, shortClassName) -> {
            if (count < 10) {
                System.out.println(ClassUtil.concatName(packageName, shortClassName));
            }
            assertThat(packageName, is(notNullValue()));
            assertThat(shortClassName, is(notNullValue()));
            assertThat(packageName,
                    packageName.startsWith("junit") || packageName.startsWith("org.junit") || packageName.startsWith("org.hamcrest"),
                    is(true));
            count++;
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
        ClassTraversalUtil.forEach(con.getJarFile(), "junit/", (ClassHandler) (packageName, shortClassName) -> {
            if (count < 10) {
                System.out.println(ClassUtil.concatName(packageName, shortClassName));
            }
            assertThat(packageName, is(notNullValue()));
            assertThat(shortClassName, is(notNullValue()));
            assertThat(packageName.startsWith("junit") || packageName.startsWith("org.junit"), is(not(true)));
            count++;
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
            ClassTraversalUtil.forEach(zis, (ClassHandler) (packageName, shortClassName) -> {
                if (count < 10) {
                    System.out.println(ClassUtil.concatName(packageName, shortClassName));
                }
                assertThat(packageName, is(notNullValue()));
                assertThat(shortClassName, is(notNullValue()));
                assertThat(packageName,
                        packageName.startsWith("junit") || packageName.startsWith("org.junit") || packageName.startsWith("org.hamcrest"),
                        is(true));
                count++;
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
            ClassTraversalUtil.forEach(zis, "junit/", (ClassHandler) (packageName, shortClassName) -> {
                if (count < 10) {
                    System.out.println(ClassUtil.concatName(packageName, shortClassName));
                }
                assertThat(packageName, is(notNullValue()));
                assertThat(shortClassName, is(notNullValue()));
                assertThat(packageName.startsWith("junit") || packageName.startsWith("org.junit"), is(not(true)));
                count++;
            });
        }
        assertTrue(count > 0);
    }

    /**
     * Module descriptors and the versioned classes of a multi-release Jar are not classes of an application.
     *
     * @throws Exception
     */
    @Test
    public void testForEach_SkipsModuleInfoAndMetaInf() throws Exception {
        final File jar = tempFolder.newFile("mr.jar");
        try (JarOutputStream out = new JarOutputStream(new FileOutputStream(jar))) {
            for (final String name : new String[] { "module-info.class", "p/A.class", "META-INF/versions/21/p/A.class",
                    "META-INF/versions/21/module-info.class", "p/package-info.class" }) {
                out.putNextEntry(new JarEntry(name));
                out.closeEntry();
            }
        }
        final List<String> expected = List.of("p.A", "p.package-info");

        final List<String> fromJar = new ArrayList<>();
        try (JarFile jarFile = new JarFile(jar)) {
            ClassTraversalUtil.forEach(jarFile,
                    (ClassHandler) (packageName, shortClassName) -> fromJar.add(ClassUtil.concatName(packageName, shortClassName)));
        }
        assertThat(fromJar, is(expected));

        final List<String> fromStream = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(jar))) {
            ClassTraversalUtil.forEach(zis,
                    (ClassHandler) (packageName, shortClassName) -> fromStream.add(ClassUtil.concatName(packageName, shortClassName)));
        }
        assertThat(fromStream, is(expected));
    }

    /**
     * A module descriptor is skipped and a link pointing back to a parent directory is not followed again.
     *
     * @throws Exception
     */
    @Test
    public void testForEachFile_ModuleInfoAndLinkLoop() throws Exception {
        final Path root = tempFolder.newFolder("root").toPath();
        Files.createFile(root.resolve("module-info.class"));
        final Path sub = Files.createDirectory(root.resolve("sub"));
        Files.createFile(sub.resolve("A.class"));
        try {
            Files.createSymbolicLink(sub.resolve("loop"), root);
        } catch (final UnsupportedOperationException | IOException e) {
            assumeNoException(e); // for example Windows without the privilege
        }

        final List<String> classes = new ArrayList<>();
        ClassTraversalUtil.forEach(root.toFile(),
                (ClassHandler) (packageName, shortClassName) -> classes.add(ClassUtil.concatName(packageName, shortClassName)));

        assertThat(classes, is(List.of("sub.A")));
    }

}
