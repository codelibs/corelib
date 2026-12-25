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
package org.codelibs.core.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;
import static org.junit.Assume.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.codelibs.core.exception.FileAccessException;
import org.codelibs.core.exception.IORuntimeException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link DynamicProperties}.
 */
public class DynamicPropertiesTest {

    private File tempDir;

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        tempDir = Files.createTempDirectory("dynprops").toFile();
    }

    /**
     * @throws Exception
     */
    @After
    public void tearDown() throws Exception {
        deleteRecursively(tempDir);
    }

    private static void deleteRecursively(final File file) {
        if (file == null || !file.exists()) {
            return;
        }
        final File[] children = file.listFiles();
        if (children != null) {
            for (final File child : children) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    private DynamicProperties newProps() {
        return new DynamicProperties(new File(tempDir, "test.properties"));
    }

    /**
     * Repeated calls faster than the check interval must not slide the throttle window and
     * suppress the modification check forever.
     *
     * @throws Exception
     */
    @Test
    public void testIsUpdated_throttleWindowDoesNotSlide() throws Exception {
        final DynamicProperties props = newProps();
        props.checkInterval = 60000L;
        // Force the real check to report "updated" whenever it actually runs.
        props.lastModified = 0L;
        final long lastChecked = System.currentTimeMillis();
        props.lastChecked = lastChecked;

        // Inside the throttle window: returns false without advancing lastChecked.
        assertFalse(props.isUpdated());
        assertEquals(lastChecked, props.lastChecked);

        // Once the interval elapses the real check must run.
        props.lastChecked = lastChecked - 60001L;
        assertTrue(props.isUpdated());
    }

    /**
     * {@link DynamicProperties#forEach} must operate on the backing properties, not the empty super class.
     *
     * @throws Exception
     */
    @Test
    public void testForEachDelegatesToInternalProperties() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        props.setProperty("b", "2");

        final Map<Object, Object> collected = new HashMap<>();
        props.forEach(collected::put);

        assertEquals(2, collected.size());
        assertEquals("1", collected.get("a"));
        assertEquals("2", collected.get("b"));
    }

    /**
     * {@link DynamicProperties#getOrDefault} must read from the backing properties.
     *
     * @throws Exception
     */
    @Test
    public void testGetOrDefaultDelegatesToInternalProperties() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");

        assertEquals("1", props.getOrDefault("a", "z"));
        assertEquals("z", props.getOrDefault("missing", "z"));
    }

    /**
     * {@link DynamicProperties#computeIfAbsent} must write to the backing properties so that
     * {@link DynamicProperties#getProperty} can read the value back.
     *
     * @throws Exception
     */
    @Test
    public void testComputeIfAbsentDelegatesToInternalProperties() throws Exception {
        final DynamicProperties props = newProps();

        props.computeIfAbsent("k", k -> "v");

        assertEquals("v", props.getProperty("k"));
    }

    /**
     * A path whose intermediate directories do not exist must be created.
     *
     * @throws Exception
     */
    @Test
    public void testConstructorCreatesMissingNestedDirectories() throws Exception {
        final File nested = new File(tempDir, "a/b/c/test.properties");

        new DynamicProperties(nested);

        assertTrue(nested.exists());
    }

    /**
     * A bare file name (no parent directory component) must not raise a {@link NullPointerException}.
     *
     * @throws Exception
     */
    @Test
    public void testConstructorWithBareFilenameDoesNotThrowNpe() throws Exception {
        final File bare = new File("dynprops_" + System.nanoTime() + ".properties");
        try {
            new DynamicProperties(bare);
            assertTrue(bare.exists());
        } finally {
            bare.delete();
        }
    }

    /**
     * @throws Exception
     */
    @Test
    public void testStoreAndLoad() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        props.setProperty("jp", "\u65e5\u672c");
        props.store();

        final DynamicProperties loaded = newProps();
        assertEquals("1", loaded.getProperty("a"));
        assertEquals("\u65e5\u672c", loaded.getProperty("jp"));
        assertNoTempFile(tempDir);
    }

    /**
     * A value that cannot be written must not destroy the stored settings.
     *
     * @throws Exception
     */
    @Test
    public void testStore_failureKeepsFileAndValues() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        props.store();
        final byte[] before = Files.readAllBytes(testFile().toPath());

        props.put("n", Integer.valueOf(1));
        assertThrows(ClassCastException.class, () -> props.store());

        assertArrayEquals(before, Files.readAllBytes(testFile().toPath()));
        props.checkInterval = 0L;
        assertEquals("1", props.getProperty("a"));
        assertNoTempFile(tempDir);
    }

    /**
     * The file is replaced, so that a reader never sees a truncated file.
     *
     * @throws Exception
     */
    @Test
    public void testStore_replacesFile() throws Exception {
        assumePosix();
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        props.store();
        final Path file = testFile().toPath();
        final byte[] before = Files.readAllBytes(file);

        try (InputStream in = Files.newInputStream(file)) {
            props.setProperty("a", "2");
            props.store();
            assertArrayEquals(before, in.readAllBytes());
        }

        assertEquals("2", newProps().getProperty("a"));
        assertNoTempFile(tempDir);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testStore_keepsPermissionsAndSymbolicLink() throws Exception {
        assumePosix();
        newProps();
        final Path file = testFile().toPath();
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r-----"));
        final Path link = new File(tempDir, "link.properties").toPath();
        Files.createSymbolicLink(link, file);

        final DynamicProperties props = new DynamicProperties(link);
        props.setProperty("a", "1");
        props.store();

        assertTrue(Files.isSymbolicLink(link));
        assertEquals("rw-r-----", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
        assertEquals("1", newProps().getProperty("a"));
        assertNoTempFile(tempDir);
    }

    /**
     * A file in a directory where no file can be created is written in place.
     *
     * @throws Exception
     */
    @Test
    public void testStore_readOnlyDirectory() throws Exception {
        assumePosix();
        final File dir = new File(tempDir, "ro");
        final File file = new File(dir, "test.properties");
        final DynamicProperties props = new DynamicProperties(file);
        Files.setPosixFilePermissions(dir.toPath(), PosixFilePermissions.fromString("r-x------"));
        try {
            props.setProperty("a", "1");
            props.store();
            assertEquals("1", new DynamicProperties(file).getProperty("a"));
        } finally {
            Files.setPosixFilePermissions(dir.toPath(), PosixFilePermissions.fromString("rwx------"));
        }
    }

    /**
     * A read-only file must not be replaced.
     *
     * @throws Exception
     */
    @Test
    public void testStore_readOnlyFile() throws Exception {
        assumePosix();
        final DynamicProperties props = newProps();
        final Path file = testFile().toPath();
        final byte[] before = Files.readAllBytes(file);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("r--------"));
        assumeFalse(Files.isWritable(file)); // root can write anyway

        props.setProperty("a", "1");

        assertThrows(FileAccessException.class, () -> props.store());
        assertArrayEquals(before, Files.readAllBytes(file));
        assertNoTempFile(tempDir);
    }

    /**
     * A file replaced by one with an older timestamp (a restored backup) must be loaded.
     *
     * @throws Exception
     */
    @Test
    public void testExternalChange_olderTimestamp() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("k", "1");
        props.store();
        props.checkInterval = 0L;

        writeExternally("k=2", -100000L);

        assertEquals("2", props.getProperty("k"));
    }

    /**
     * A file which cannot be parsed keeps the previous values without an exception.
     *
     * @throws Exception
     */
    @Test
    public void testExternalChange_brokenFile() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("k", "1");
        props.store();
        props.checkInterval = 0L;

        writeExternally("k=\\uZZZZ", 10000L);
        assertEquals("1", props.getProperty("k"));
        assertEquals("1", props.getProperty("k"));

        writeExternally("k=3", 20000L);
        assertEquals("3", props.getProperty("k"));
    }

    /**
     * A file which cannot be read is read again later, even if its timestamp does not change.
     *
     * @throws Exception
     */
    @Test
    public void testExternalChange_unreadableFile() throws Exception {
        assumePosix();
        final DynamicProperties props = newProps();
        props.setProperty("k", "1");
        props.store();
        props.checkInterval = 0L;
        writeExternally("k=2", 10000L);
        final Path file = testFile().toPath();
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("---------"));
        try {
            assumeFalse(Files.isReadable(file)); // root can read anyway
            assertEquals("1", props.getProperty("k"));
        } finally {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        }
        assertEquals("2", props.getProperty("k"));
    }

    /**
     * A modification loads a changed file first, even within the check interval, so that it is not dropped later.
     *
     * @throws Exception
     */
    @Test
    public void testSetProperty_loadsChangedFileFirst() throws Exception {
        final DynamicProperties props = newProps();
        props.checkInterval = 60000L;
        props.lastChecked = System.currentTimeMillis();
        writeExternally("k=2", 10000L);

        props.setProperty("x", "y");

        props.checkInterval = 0L;
        assertEquals("y", props.getProperty("x"));
        assertEquals("2", props.getProperty("k"));
    }

    /**
     * A change of the file between two modifications must not drop the first one.
     *
     * @throws Exception
     */
    @Test
    public void testSetProperty_keepsUnstoredValuesWhenFileChanges() throws Exception {
        final DynamicProperties props = newProps();
        props.checkInterval = 60000L;
        props.lastChecked = System.currentTimeMillis();
        props.setProperty("x", "1");
        writeExternally("k=2", 10000L);

        props.setProperty("y", "3");

        assertEquals("1", props.getProperty("x"));
        assertEquals("3", props.getProperty("y"));
    }

    /**
     * A value set while another thread reloads the file must not be lost.
     *
     * @throws Exception
     */
    @Test
    public void testSetProperty_duringReload() throws Exception {
        newProps();
        final AtomicBoolean block = new AtomicBoolean();
        final CountDownLatch loading = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final DynamicProperties props = new DynamicProperties(testFile()) {
            private static final long serialVersionUID = 1L;

            @Override
            public synchronized void load() {
                if (block.compareAndSet(true, false)) {
                    loading.countDown();
                    try {
                        release.await(10, TimeUnit.SECONDS);
                    } catch (final InterruptedException e) {
                        throw new IllegalStateException(e);
                    }
                }
                super.load();
            }
        };
        props.checkInterval = 0L;
        writeExternally("k=2", 10000L);
        block.set(true);

        final Thread reader = new Thread(() -> props.getProperty("k"));
        reader.start();
        assertTrue(loading.await(10, TimeUnit.SECONDS));
        props.checkInterval = 60000L; // the writer does not have to find the change by itself
        final Thread writer = new Thread(() -> props.setProperty("x", "y"));
        writer.start();
        writer.join(500L); // it waits for the reload
        release.countDown();
        reader.join(10000L);
        writer.join(10000L);

        props.checkInterval = 0L;
        assertEquals("y", props.getProperty("x"));
        assertEquals("2", props.getProperty("k"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testReload() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        final File other = new File(tempDir, "other.properties");

        // a missing file is created with the current values
        props.reload(other.getAbsolutePath());

        assertTrue(other.isFile());
        assertEquals("1", new DynamicProperties(other).getProperty("a"));
        assertEquals("1", props.getProperty("a"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testReload_failureKeepsPreviousFile() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        props.store();
        final Path broken = new File(tempDir, "broken.properties").toPath();
        Files.writeString(broken, "a=\\uZZZZ", StandardCharsets.ISO_8859_1);

        assertThrows(IllegalArgumentException.class, () -> props.reload(broken.toString()));
        assertThrows(FileAccessException.class, () -> props.reload(null));
        assertThrows(FileAccessException.class, () -> props.reload(tempDir.getAbsolutePath()));

        assertEquals(testFile(), props.propertiesFile);
        props.store();
        assertEquals("a=\\uZZZZ", Files.readString(broken, StandardCharsets.ISO_8859_1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLoad_missingFile() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("a", "1");
        assertTrue(testFile().delete());

        assertThrows(IORuntimeException.class, () -> props.load());

        props.checkInterval = 0L;
        assertEquals("1", props.getProperty("a"));
    }

    /**
     * A failed load from a stream must not hide a pending file change.
     *
     * @throws Exception
     */
    @Test
    public void testLoadFromStream_failureKeepsPendingChange() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("k", "1");
        props.store();
        props.checkInterval = 0L;
        writeExternally("k=2", 10000L);

        final byte[] broken = "a=\\uZZZZ".getBytes(StandardCharsets.ISO_8859_1);
        assertThrows(IllegalArgumentException.class, () -> props.load(new ByteArrayInputStream(broken)));

        assertEquals("2", props.getProperty("k"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testClone_containsUnstoredValues() throws Exception {
        final DynamicProperties props = newProps();
        props.setProperty("k", "v");

        final DynamicProperties copy = (DynamicProperties) props.clone();

        assertEquals("v", copy.getProperty("k"));
        assertEquals(props, copy);
        copy.setProperty("k", "w");
        assertEquals("v", props.getProperty("k"));
        assertNotEquals(props, copy);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testClone_doesNotCreateFile() throws Exception {
        final DynamicProperties props = newProps();
        assertTrue(testFile().delete());

        final DynamicProperties copy = (DynamicProperties) props.clone();

        assertNull(copy.getProperty("k"));
        assertFalse(testFile().exists());
    }

    /**
     * A clock which is set back must not stop the checks.
     *
     * @throws Exception
     */
    @Test
    public void testIsUpdated_clockSetBack() throws Exception {
        final DynamicProperties props = newProps();
        writeExternally("k=2", 10000L);
        props.lastChecked = System.currentTimeMillis() + 3600000L;

        assertTrue(props.isUpdated());
    }

    /**
     * @throws Exception
     */
    @Test
    public void testConstructor_concurrentDirectoryCreation() throws Exception {
        final int threads = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            for (int round = 0; round < 100; round++) {
                final File dir = new File(tempDir, "r" + round + "/x");
                final CountDownLatch start = new CountDownLatch(1);
                final List<Future<DynamicProperties>> futures = new ArrayList<>();
                for (int i = 0; i < threads; i++) {
                    final File file = new File(dir, i + ".properties");
                    final Callable<DynamicProperties> task = () -> {
                        start.await();
                        return new DynamicProperties(file);
                    };
                    futures.add(executor.submit(task));
                }
                start.countDown();
                for (final Future<DynamicProperties> future : futures) {
                    future.get(10, TimeUnit.SECONDS);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private File testFile() {
        return new File(tempDir, "test.properties");
    }

    /** Writes the file as another process would do and gives it a timestamp relative to the current one. */
    private void writeExternally(final String content, final long offset) throws IOException {
        final Path file = testFile().toPath();
        final long timestamp = Files.getLastModifiedTime(file).toMillis();
        Files.writeString(file, content, StandardCharsets.ISO_8859_1);
        Files.setLastModifiedTime(file, FileTime.fromMillis(timestamp + offset));
    }

    private static void assumePosix() {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
    }

    private static void assertNoTempFile(final File dir) {
        for (final String name : dir.list()) {
            assertFalse(name, name.endsWith(".tmp"));
        }
    }
}
