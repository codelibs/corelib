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
import static org.junit.Assert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;

import org.codelibs.core.net.URLUtil;
import org.junit.Test;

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

    File outputFile = new File(inputFile.getParentFile(), ".out");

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

}
