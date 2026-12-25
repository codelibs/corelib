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

import static org.codelibs.core.io.FileUtil.readBytes;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.codelibs.core.exception.EmptyArgumentException;
import org.codelibs.core.exception.IORuntimeException;
import org.codelibs.core.exception.NullArgumentException;
import org.codelibs.core.net.URLUtil;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author koichik
 *
 */
public class FileUtilTest {

    URL url = ResourceUtil.getResource(getClass().getName().replace('.', '/') + ".txt");

    File inputFile = URLUtil.toFile(url);

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * @throws Exception
     */
    @Test
    public void testFileToFile() throws Exception {
        final byte[] bytes = readBytes(inputFile);
        assertThat(bytes, is("あいうえお".getBytes("UTF-8")));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testReadUTF8() throws Exception {
        assertThat(FileUtil.readUTF8(getPath("hoge_utf8.txt")), is("あ"));
    }

    /**
     * Test isPathSafe with safe path
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_SafePath() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();
        final Path safePath = baseDir.resolve("subdir/file.txt");

        assertTrue("Safe path should be allowed", FileUtil.isPathSafe(safePath, baseDir));
    }

    /**
     * Test isRealPathSafe with an existing file inside the base and a non-existent path.
     *
     * @throws Exception
     */
    @Test
    public void testIsRealPathSafe_ExistingInsideAndMissing() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();
        final File inside = tempFolder.newFile("inside.txt");

        assertTrue("Existing file inside base should be allowed", FileUtil.isRealPathSafe(inside.toPath(), baseDir));
        assertFalse("Non-existent path should be rejected", FileUtil.isRealPathSafe(baseDir.resolve("missing.txt"), baseDir));
    }

    /**
     * Test that isRealPathSafe rejects a symbolic link inside the base that escapes it,
     * whereas the lexical isPathSafe is fooled.
     *
     * @throws Exception
     */
    @Test
    public void testIsRealPathSafe_SymlinkEscapingBaseIsRejected() throws Exception {
        final Path root = tempFolder.getRoot().toPath();
        final Path baseDir = Files.createDirectory(root.resolve("base"));
        final Path outsideDir = Files.createDirectory(root.resolve("outside"));
        final Path secret = Files.createFile(outsideDir.resolve("secret.txt"));

        final Path link = baseDir.resolve("link");
        try {
            Files.createSymbolicLink(link, secret);
        } catch (final UnsupportedOperationException | IOException e) {
            // Symbolic links may be unsupported (e.g. Windows without privilege); skip the test.
            org.junit.Assume.assumeNoException(e);
        }

        assertTrue("Lexical check is fooled by the link", FileUtil.isPathSafe(link, baseDir));
        assertFalse("Real-path check resolves the escape", FileUtil.isRealPathSafe(link, baseDir));
    }

    /**
     * Test isPathSafe with path traversal attempt
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_PathTraversalAttempt() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();
        final Path traversalPath = baseDir.resolve("../../../etc/passwd");

        assertFalse("Path traversal should be blocked", FileUtil.isPathSafe(traversalPath, baseDir));
    }

    /**
     * Test isPathSafe with File objects
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_WithFiles() throws Exception {
        final File baseDir = tempFolder.getRoot();
        final File safeFile = new File(baseDir, "subdir/file.txt");
        final File unsafeFile = new File(baseDir, "../../../etc/passwd");

        assertTrue("Safe file should be allowed", FileUtil.isPathSafe(safeFile, baseDir));
        assertFalse("Unsafe file should be blocked", FileUtil.isPathSafe(unsafeFile, baseDir));
    }

    /**
     * Test isPathSafe with path inside base directory
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_PathInsideBase() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();
        final Path subDir = Files.createDirectory(baseDir.resolve("subdir"));
        final Path file = Files.createFile(subDir.resolve("test.txt"));

        assertTrue("Path inside base should be allowed", FileUtil.isPathSafe(file, baseDir));
    }

    /**
     * Test isPathSafe with path outside base directory
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_PathOutsideBase() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();
        final Path outsidePath = Paths.get("/tmp/outside.txt");

        assertFalse("Path outside base should be blocked", FileUtil.isPathSafe(outsidePath, baseDir));
    }

    /**
     * Test isPathSafe with same path as base
     *
     * @throws Exception
     */
    @Test
    public void testIsPathSafe_SameAsBase() throws Exception {
        final Path baseDir = tempFolder.getRoot().toPath();

        assertTrue("Base directory itself should be allowed", FileUtil.isPathSafe(baseDir, baseDir));
    }

    /**
     * Test readBytes with large file throws exception
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_LargeFile() throws Exception {
        final File largeFile = tempFolder.newFile("large.dat");

        // Create a file larger than MAX_BUF_SIZE (10MB)
        // Write 11MB of data
        try (FileOutputStream fos = new FileOutputStream(largeFile)) {
            final byte[] chunk = new byte[1024 * 1024]; // 1MB
            for (int i = 0; i < 11; i++) { // Write 11MB
                fos.write(chunk);
            }
        }

        try {
            FileUtil.readBytes(largeFile);
            fail("Expected IORuntimeException for large file");
        } catch (final IORuntimeException e) {
            assertTrue("Error message should mention file size", e.getMessage().contains("File too large"));
        }
    }

    /**
     * Test readBytes with file within size limit
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_NormalFile() throws Exception {
        final File normalFile = tempFolder.newFile("normal.txt");
        final String content = "Test content for normal file";

        try (FileOutputStream fos = new FileOutputStream(normalFile)) {
            fos.write(content.getBytes("UTF-8"));
        }

        final byte[] result = FileUtil.readBytes(normalFile);
        assertThat(new String(result, "UTF-8"), is(content));
    }

    /**
     * Test readBytes with empty file
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_EmptyFile() throws Exception {
        final File emptyFile = tempFolder.newFile("empty.txt");

        final byte[] result = FileUtil.readBytes(emptyFile);
        assertThat(result.length, is(0));
    }

    /**
     * Test readBytes with null file throws exception
     */
    @Test
    public void testReadBytes_NullFile() {
        try {
            FileUtil.readBytes(null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Test isPathSafe with null path throws exception
     */
    @Test
    public void testIsPathSafe_NullPath() {
        final Path baseDir = tempFolder.getRoot().toPath();
        try {
            FileUtil.isPathSafe((Path) null, baseDir);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Test isPathSafe with null base directory throws exception
     */
    @Test
    public void testIsPathSafe_NullBase() {
        final Path path = Paths.get("/tmp/test.txt");
        try {
            FileUtil.isPathSafe(path, null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            // Expected
        }
    }

    /**
     * Test readBytes with custom maxSize - file within limit
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_CustomMaxSize_WithinLimit() throws Exception {
        final File file = tempFolder.newFile("small.txt");
        final String content = "Small content";
        final FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(content.getBytes("UTF-8"));
        } finally {
            out.close();
        }

        // Set maxSize larger than file size
        final byte[] bytes = FileUtil.readBytes(file, 1024);
        assertThat(new String(bytes, "UTF-8"), is(content));
    }

    /**
     * Test readBytes with custom maxSize - file exceeds limit
     *
     * @throws Exception
     */
    @Test(expected = IORuntimeException.class)
    public void testReadBytes_CustomMaxSize_ExceedsLimit() throws Exception {
        final File file = tempFolder.newFile("medium.txt");
        final byte[] data = new byte[1024]; // 1KB
        final FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(data);
        } finally {
            out.close();
        }

        // Set maxSize smaller than file size (should throw exception)
        FileUtil.readBytes(file, 512);
    }

    /**
     * Test readBytes with custom maxSize of zero
     *
     * @throws Exception
     */
    @Test(expected = IORuntimeException.class)
    public void testReadBytes_CustomMaxSize_Zero() throws Exception {
        final File file = tempFolder.newFile("any.txt");
        final FileOutputStream out = new FileOutputStream(file);
        try {
            out.write("content".getBytes("UTF-8"));
        } finally {
            out.close();
        }

        // Set maxSize to zero (should throw exception for any non-empty file)
        FileUtil.readBytes(file, 0);
    }

    /**
     * Test readBytes with custom maxSize for empty file
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_CustomMaxSize_EmptyFile() throws Exception {
        final File file = tempFolder.newFile("empty.txt");

        // Empty file should work with any maxSize including 0
        final byte[] bytes = FileUtil.readBytes(file, 0);
        assertThat(bytes.length, is(0));
    }

    /**
     * Test readBytes with very large custom maxSize
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_CustomMaxSize_VeryLarge() throws Exception {
        final File file = tempFolder.newFile("test.txt");
        final String content = "Test content";
        final FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(content.getBytes("UTF-8"));
        } finally {
            out.close();
        }

        // Set maxSize very large
        final byte[] bytes = FileUtil.readBytes(file, Long.MAX_VALUE);
        assertThat(new String(bytes, "UTF-8"), is(content));
    }

    /**
     * Test readBytes returns the complete content for a multi-megabyte file, so
     * that a partial channel read cannot leave the trailing bytes zero-filled.
     *
     * @throws Exception
     */
    @Test
    public void testReadBytes_LargeContentIsComplete() throws Exception {
        final File file = tempFolder.newFile("large_complete.dat");
        final byte[] expected = new byte[3 * 1024 * 1024 + 123]; // ~3MB, not buffer-aligned
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) (i * 31 + 7);
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(expected);
        }

        final byte[] actual = FileUtil.readBytes(file, expected.length);
        assertThat(actual.length, is(expected.length));
        assertThat(actual, is(expected));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testWriteBytes() throws Exception {
        final File file = new File(tempFolder.getRoot(), "written.dat");
        final byte[] bytes = { 0, 1, 2, 3 };

        FileUtil.writeBytes(file.getPath(), bytes);

        assertThat(Files.readAllBytes(file.toPath()), is(bytes));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testWriteBytes_InvalidArguments() throws Exception {
        final File file = tempFolder.newFile("kept.dat");
        Files.writeString(file.toPath(), "content");

        assertThrows(EmptyArgumentException.class, () -> FileUtil.writeBytes(null, new byte[0]));
        assertThrows(EmptyArgumentException.class, () -> FileUtil.writeBytes("", new byte[0]));
        assertThrows(NullArgumentException.class, () -> FileUtil.writeBytes(file.getPath(), null));
        assertThat(Files.readString(file.toPath()), is("content"));
    }

    /**
     * Single byte text fills a buffer of the file size exactly; that must not count as exceeding the limit.
     *
     * @throws Exception
     */
    @Test
    public void testReadUTF8_LargeAsciiFile() throws Exception {
        final File file = tempFolder.newFile("ascii.txt");
        final String content = "a".repeat(6 * 1024 * 1024);
        Files.writeString(file.toPath(), content);

        assertThat(FileUtil.readUTF8(file).equals(content), is(true));
        assertThat(FileUtil.readText(file, "UTF-8").length(), is(content.length()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testRead_SizeLimit() throws Exception {
        final int limit = FileUtil.MAX_BUF_SIZE;

        assertThat(FileUtil.read(new StringReader("a".repeat(limit)), limit).length(), is(limit));
        assertThrows(IORuntimeException.class, () -> FileUtil.read(new StringReader("a".repeat(limit + 1)), limit));
        assertThrows(IORuntimeException.class, () -> FileUtil.read(new StringReader("a".repeat(limit + 1)), 0));
    }

    /**
     * The buffer grows whatever the initial capacity is.
     *
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testRead_InitialCapacity() throws Exception {
        final String content = "0123456789".repeat(1000);

        for (final int capacity : new int[] { -1, 0, 1, content.length(), Integer.MAX_VALUE }) {
            assertThat(FileUtil.read(new StringReader(content), capacity), is(content));
        }
    }

    /**
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testReadBytes_NamedPipe() throws Exception {
        final byte[] content = "x".repeat(10000).getBytes(StandardCharsets.US_ASCII);

        assertThat(FileUtil.readBytes(CopyUtilTest.newFifo(tempFolder.newFolder(), content)), is(content));
    }

    /**
     * The limit applies although a pipe reports no size.
     *
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testReadBytes_NamedPipeOverLimit() throws Exception {
        final File fifo = CopyUtilTest.newFifo(tempFolder.newFolder(), new byte[100]);

        assertThrows(IORuntimeException.class, () -> FileUtil.readBytes(fifo, 99));
    }

    /**
     * @throws Exception
     */
    @Test(timeout = 20000)
    public void testDeleteInBackground() throws Exception {
        final File file = tempFolder.newFile("delete.txt");

        FileUtil.deleteInBackground(file);

        while (file.exists()) {
            Thread.sleep(50);
        }
    }

    private String getPath(final String fileName) {
        return getClass().getName().replace('.', '/').replaceFirst(getClass().getSimpleName(), fileName);
    }

}
