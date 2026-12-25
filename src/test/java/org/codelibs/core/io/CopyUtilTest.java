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

import static org.codelibs.core.io.CopyUtil.copy;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import static org.junit.Assume.assumeFalse;
import static org.junit.Assume.assumeNoException;
import static org.junit.Assume.assumeTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.codelibs.core.exception.IORuntimeException;
import org.codelibs.core.net.URLUtil;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author koichik
 */
public class CopyUtilTest {

    static byte[] srcBytes = new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };

    static String srcString = "ABCDEFGHIJKLMN";

    static String urlString = "あいうえお";

    InputStream is = new ByteArrayInputStream(srcBytes);

    ByteArrayOutputStream os = new ByteArrayOutputStream();

    Reader reader = new StringReader(srcString);

    StringWriter writer = new StringWriter();

    StringBuilder builder = new StringBuilder();

    URL url = ResourceUtil.getResource(getClass().getName().replace('.', '/') + ".txt");

    File inputFile = URLUtil.toFile(url);

    File outputFile;

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        outputFile = tempFolder.newFile("out");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testIsToOs() throws Exception {
        final long result = copy(is, os);
        assertThat(result, is((long) srcBytes.length));
        assertThat(os.toByteArray(), is(srcBytes));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testReaderToWriter() throws Exception {
        final long result = copy(reader, writer);
        assertThat(result, is((long) srcString.length()));
        assertThat(writer.toString(), is(srcString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testBytesToOs() throws Exception {
        final long result = copy(srcBytes, os);
        assertThat(result, is((long) srcBytes.length));
        assertThat(os.toByteArray(), is(srcBytes));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testStringToWriter() throws Exception {
        final long result = copy(srcString, writer);
        assertThat(result, is((long) srcString.length()));
        assertThat(writer.toString(), is(srcString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testReaderToStringBuilder() throws Exception {
        final long result = copy(reader, builder);
        assertThat(result, is((long) srcString.length()));
        assertThat(new String(builder), is(srcString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testUrlToWriter() throws Exception {
        final long result = copy(url, "UTF-8", writer);
        assertThat(result, is((long) urlString.length()));
        assertThat(writer.toString(), is(urlString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testFileToWriter() throws Exception {
        final long result = copy(inputFile, "UTF-8", writer);
        assertThat(result, is((long) urlString.length()));
        assertThat(writer.toString(), is(urlString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testFileToFile() throws Exception {
        long result = copy(inputFile, outputFile);
        assertThat(result, is((long) urlString.getBytes("UTF-8").length));

        result = copy(outputFile, "UTF-8", writer);
        assertThat(writer.toString(), is(urlString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testFileToFile_Encoding() throws Exception {
        long result = copy(inputFile, "UTF-8", outputFile, "Shift_JIS");
        assertThat(result, is((long) urlString.length()));

        result = copy(outputFile, "Shift_JIS", writer);
        assertThat(writer.toString(), is(urlString));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testUrlToFile() throws Exception {
        long result = copy(url, outputFile);
        assertThat(result, is((long) urlString.getBytes("UTF-8").length));

        result = copy(outputFile, "UTF-8", writer);
        assertThat(writer.toString(), is(urlString));
    }

    /**
     * Copying a multi-megabyte file must transfer every byte, even when the
     * underlying channel transfer completes in more than one step.
     *
     * @throws Exception
     */
    @Test
    public void testFileToFile_LargeContentIsComplete() throws Exception {
        final File src = File.createTempFile("copyutil-src", ".dat");
        final File dest = File.createTempFile("copyutil-dest", ".dat");
        try {
            final byte[] expected = new byte[3 * 1024 * 1024 + 123]; // ~3MB, not buffer-aligned
            for (int i = 0; i < expected.length; i++) {
                expected[i] = (byte) (i * 31 + 7);
            }
            try (FileOutputStream fos = new FileOutputStream(src)) {
                fos.write(expected);
            }

            final long result = copy(src, dest);
            assertThat(result, is((long) expected.length));
            assertThat(FileUtil.readBytes(dest, expected.length), is(expected));
        } finally {
            src.delete();
            dest.delete();
        }
    }

    /**
     * Copying into a file output stream appends after what the caller has already written to it.
     *
     * @throws Exception
     */
    @Test
    public void testIsToFileOs_KeepsWrittenContent() throws Exception {
        final File dest = File.createTempFile("copyutil-dest", ".dat");
        try {
            try (FileOutputStream fos = new FileOutputStream(dest)) {
                fos.write(new byte[] { 'H', 'D' });
                final long result = copy(is, fos);
                assertThat(result, is((long) srcBytes.length));
            }
            final byte[] expected = new byte[srcBytes.length + 2];
            expected[0] = 'H';
            expected[1] = 'D';
            System.arraycopy(srcBytes, 0, expected, 2, srcBytes.length);
            assertThat(FileUtil.readBytes(dest), is(expected));
        } finally {
            dest.delete();
        }
    }

    /**
     * A file input stream is copied from its current position, like any other stream, and is left at the end.
     *
     * @throws Exception
     */
    @Test
    public void testFileInputStream_FromCurrentPosition() throws Exception {
        final File src = newFile("HEADERbody");
        try (FileInputStream in = new FileInputStream(src)) {
            in.readNBytes(6);
            assertThat(copy(in, outputFile), is(4L));
            assertThat(Files.readString(outputFile.toPath()), is("body"));
            assertThat(in.read(), is(-1));
        }
        try (FileInputStream in = new FileInputStream(src)) {
            in.readNBytes(6);
            assertThat(copy(in, os), is(4L));
            assertThat(os.toString(), is("body"));
            assertThat(in.read(), is(-1));
        }
    }

    /**
     * A named pipe has no size and cannot seek, but its content must still be copied.
     *
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testFileToFile_NamedPipe() throws Exception {
        final byte[] content = "x".repeat(10000).getBytes(StandardCharsets.US_ASCII);
        final File fifo = newFifo(tempFolder.getRoot(), content);

        assertThat(copy(fifo, outputFile), is((long) content.length));
        assertThat(Files.readAllBytes(outputFile.toPath()), is(content));
    }

    /**
     * Opening the output truncates it, so copying a file onto itself is rejected and the file is kept.
     *
     * @throws Exception
     */
    @Test
    public void testCopyOntoItself() throws Exception {
        final File file = newFile("content");
        final File sameFile = new File(new File(file.getParentFile(), "."), file.getName());
        final URL fileUrl = file.toURI().toURL();

        final Runnable[] copies = { () -> copy(file, file), () -> copy(file, sameFile), () -> copy(file, "UTF-8", file),
                () -> copy(file, file, "UTF-8"), () -> copy(file, "Shift_JIS", file, "UTF-8"), () -> copy(fileUrl, file),
                () -> copy(fileUrl, "UTF-8", file), () -> copy(fileUrl, file, "UTF-8"), () -> copy(fileUrl, "Shift_JIS", file, "UTF-8") };
        for (final Runnable runnable : copies) {
            assertThrows(IORuntimeException.class, runnable::run);
            assertThat(Files.readString(file.toPath()), is("content"));
        }
    }

    /**
     * An unknown encoding must be reported before the output file is truncated.
     *
     * @throws Exception
     */
    @Test
    public void testUnknownEncodingKeepsOutputFile() throws Exception {
        final File file = newFile("content");
        final File src = newFile("source");
        final URL srcUrl = src.toURI().toURL();

        final Runnable[] copies = { () -> copy("x", file, "UTF_8N"), () -> copy(src, file, "UTF_8N"), () -> copy(srcUrl, "UTF_8N", file),
                () -> copy(srcUrl, "UTF_8N", file, "UTF-8"), () -> copy(srcUrl, file, "bad name") };
        for (final Runnable runnable : copies) {
            assertThrows(IORuntimeException.class, runnable::run);
            assertThat(Files.readString(file.toPath()), is("content"));
        }
    }

    /**
     * A stateful encoding needs its closing escape sequence, and the stream must stay open.
     *
     * @throws Exception
     */
    @Test
    public void testTextToOutputStream_StatefulEncoding() throws Exception {
        final String text = "あ";
        final byte[] expected = text.getBytes("ISO-2022-JP");

        final CloseCheckOutputStream fromString = new CloseCheckOutputStream();
        assertThat(copy(text, fromString, "ISO-2022-JP"), is(1L));
        assertThat(fromString.toByteArray(), is(expected));
        assertThat(fromString.closed, is(false));

        final CloseCheckOutputStream fromReader = new CloseCheckOutputStream();
        assertThat(copy(new StringReader(text), fromReader, "ISO-2022-JP"), is(1L));
        assertThat(fromReader.toByteArray(), is(expected));
        assertThat(fromReader.closed, is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testBytesToFile() throws Exception {
        assertThat(copy(srcBytes, outputFile), is((long) srcBytes.length));
        assertThat(Files.readAllBytes(outputFile.toPath()), is(srcBytes));
    }

    private File newFile(final String content) throws IOException {
        final File file = tempFolder.newFile();
        Files.writeString(file.toPath(), content);
        return file;
    }

    /** Creates a named pipe which delivers the content once; skips the test where there is none, as on Windows. */
    static File newFifo(final File dir, final byte[] content) throws InterruptedException {
        assumeFalse(System.getProperty("os.name").startsWith("Windows"));
        final File fifo = new File(dir, "fifo");
        try {
            assumeTrue(new ProcessBuilder("mkfifo", fifo.getPath()).start().waitFor() == 0);
        } catch (final IOException e) {
            assumeNoException(e);
        }
        final Thread writer = new Thread(() -> {
            try (OutputStream out = new FileOutputStream(fifo)) {
                out.write(content);
            } catch (final IOException ignore) {
                // the reader has gone
            }
        });
        writer.setDaemon(true);
        writer.start();
        return fifo;
    }

    private static class CloseCheckOutputStream extends ByteArrayOutputStream {

        boolean closed;

        @Override
        public void close() {
            closed = true;
        }
    }

}
