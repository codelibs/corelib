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

import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.net.URL;
import java.nio.channels.FileChannel;
import java.nio.file.Files;

import org.codelibs.core.exception.IORuntimeException;
import org.codelibs.core.net.URLUtil;
import org.codelibs.core.nio.ChannelUtil;

/**
 * Utility for copying.
 * <p>
 * The combinations of input and output types and the unit of elements copied are as follows:
 * </p>
 * <table border="1">
 * <caption>Elements for copying instances</caption>
 * <tr>
 * <th rowspan="2">Input type</th>
 * <th colspan="4">Output type</th>
 * </tr>
 * <tr>
 * <th>{@link OutputStream}</th>
 * <th>{@link Writer}</th>
 * <th>{@link File}</th>
 * <th>{@link StringBuilder}</th>
 * </tr>
 * <tr>
 * <th>{@link InputStream}</th>
 * <td>bytes</td>
 * <td>characters</td>
 * <td>bytes, characters</td>
 * <td>characters</td>
 * </tr>
 * <tr>
 * <th>{@link Reader}</th>
 * <td>characters</td>
 * <td>characters</td>
 * <td>characters</td>
 * <td>characters</td>
 * </tr>
 * <tr>
 * <th>{@link File}</th>
 * <td>bytes</td>
 * <td>characters</td>
 * <td>bytes, characters</td>
 * <td>characters</td>
 * </tr>
 * <tr>
 * <th>{@link URL}</th>
 * <td>bytes</td>
 * <td>characters</td>
 * <td>bytes, characters</td>
 * <td>characters</td>
 * </tr>
 * <tr>
 * <th>{@literal byte[]}</th>
 * <td>bytes</td>
 * <td>characters</td>
 * <td>bytes, characters</td>
 * <td>characters</td>
 * </tr>
 * <tr>
 * <th>{@link String}</th>
 * <td>characters</td>
 * <td>characters</td>
 * <td>characters</td>
 * <td>&times;</td>
 * </tr>
 * </table>
 * <p>
 * Methods that take {@link InputStream}/{@link OutputStream}/{@link Reader}/{@link Writer} as arguments do not call {@link Closeable#close()} on the arguments. The caller is responsible for closing them.
 * </p>
 * <p>
 * Where no encoding is specified, the default charset ({@link java.nio.charset.Charset#defaultCharset()}) is used.
 * It is UTF-8 unless overridden with the {@code file.encoding} system property.
 * </p>
 * <p>
 * Any {@link IOException} thrown by these methods is wrapped and thrown as an {@link IORuntimeException}.
 * </p>
 *
 * @author koichik
 */
public abstract class CopyUtil {

    /**
     * Do not instantiate.
     */
    protected CopyUtil() {
    }

    /** Buffer size used for copying. */
    protected static final int DEFAULT_BUF_SIZE = 4096;

    // ////////////////////////////////////////////////////////////////
    // from InputStream to OutputStream
    //
    /**
     * Copies from an input stream to an output stream.
     * <p>
     * Neither the input stream nor the output stream is closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final InputStream in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        if (in instanceof FileInputStream) {
            if (out instanceof FileOutputStream) {
                return copyInternal((FileInputStream) in, (FileOutputStream) out);
            }
            return copyInternal((FileInputStream) in, wrap(out));
        }
        if (out instanceof FileOutputStream) {
            return copyInternal(wrap(in), (FileOutputStream) out);
        }
        return copyInternal(wrap(in), wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from InputStream to Writer
    //
    /**
     * Copies from an input stream to a writer using the default charset.
     * <p>
     * Neither the input stream nor the writer is closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final InputStream in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = new InputStreamReader(wrap(in));
        return copyInternal(is, wrap(out));
    }

    /**
     * Copies from an input stream to a writer using the specified encoding.
     * <p>
     * Neither the input stream nor the writer is closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final InputStream in, final String encoding, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(wrap(in), encoding);
        return copyInternal(is, wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from InputStream to File
    //
    /**
     * Copies from an input stream to a file.
     * <p>
     * The input stream is not closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final InputStream in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (FileOutputStream os = OutputStreamUtil.create(out)) {
            if (in instanceof FileInputStream) {
                return copyInternal((FileInputStream) in, os);
            }
            return copyInternal(wrap(in), os);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from InputStream to StringBuilder
    //
    /**
     * Copies from an input stream to a {@link StringBuilder} using the default charset.
     * <p>
     * The input stream is not closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final InputStream in, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = new InputStreamReader(wrap(in));
        return copyInternal(is, out);
    }

    /**
     * Copies from an input stream to a {@link StringBuilder} using the specified encoding.
     * <p>
     * The input stream is not closed.
     * </p>
     *
     * @param in the input stream (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final InputStream in, final String encoding, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(wrap(in), encoding);
        return copyInternal(is, out);
    }

    // ////////////////////////////////////////////////////////////////
    // from Reader to OutputStream
    //
    /**
     * Copies from a reader to an output stream using the default charset.
     * <p>
     * Neither the reader nor the output stream is closed.
     * </p>
     *
     * @param in the reader (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (Writer os = new OutputStreamWriter(new NonClosingOutputStream(wrap(out)))) {
            return copyInternal(wrap(in), os);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies from a reader to an output stream using the specified encoding.
     * <p>
     * Neither the reader nor the output stream is closed.
     * </p>
     *
     * @param in the reader (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final OutputStream out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        try (Writer os = WriterUtil.create(new NonClosingOutputStream(wrap(out)), encoding)) {
            return copyInternal(wrap(in), os);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from Reader to Writer
    //
    /**
     * Copies from a reader to a writer.
     * <p>
     * Neither the reader nor the writer is closed.
     * </p>
     *
     * @param in the reader (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        return copyInternal(wrap(in), wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from Reader to File
    //
    /**
     * Copies from a reader to a file using the default charset.
     * <p>
     * The reader is not closed.
     * </p>
     *
     * @param in the reader (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (Writer os = WriterUtil.create(out)) {
            return copyInternal(wrap(in), wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies from a reader to a file using the specified encoding.
     *
     * @param in the reader (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final File out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        try (Writer os = WriterUtil.create(out, encoding)) {
            return copyInternal(wrap(in), wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from Reader to StringBuilder
    //
    /**
     * Copies from a reader to a {@link StringBuilder}.
     * <p>
     * The reader is not closed.
     * </p>
     *
     * @param in the reader (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final Reader in, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        return copyInternal(wrap(in), out);
    }

    // ////////////////////////////////////////////////////////////////
    // from File to OutputStream
    //
    /**
     * Copies from a file to an output stream.
     * <p>
     * The output stream is not closed.
     * </p>
     *
     * @param in the file (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final File in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final FileInputStream is = InputStreamUtil.create(in);
        try {
            if (out instanceof FileOutputStream) {
                return copyInternal(is, (FileOutputStream) out);
            }
            return copyInternal(is, wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from File to Writer
    //
    /**
     * Copies from a file to a writer using the default charset.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the file (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final File in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(in);
        try {
            return copyInternal(wrap(is), wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a file to a writer using the specified encoding.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final File in, final String encoding, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(in, encoding);
        try {
            return copyInternal(wrap(is), wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from File to File
    //
    /**
     * Copies from a file to a file.
     *
     * @param in the input file (must not be {@literal null})
     * @param out the output file (must not be {@literal null})
     * @return the number of bytes copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final File in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final FileInputStream is = InputStreamUtil.create(in);
        try {
            assertNotSameFile(in, out);
            try (FileOutputStream os = OutputStreamUtil.create(out)) {
                return copyInternal(is, os);
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a file with the specified encoding to a file with the default charset.
     *
     * @param in the input file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the output file (must not be {@literal null})
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final File in, final String encoding, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(in, encoding);
        try {
            assertNotSameFile(in, out);
            try (Writer os = WriterUtil.create(out)) {
                return copyInternal(wrap(is), wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a file with the default charset to a file with the specified encoding.
     *
     * @param in the input file (must not be {@literal null})
     * @param out the output file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final File in, final File out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        final Reader is = ReaderUtil.create(in);
        try {
            assertNotSameFile(in, out);
            try (Writer os = WriterUtil.create(out, encoding)) {
                return copyInternal(wrap(is), wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a file with the specified encoding to a file with the specified encoding.
     *
     * @param in the input file (must not be {@literal null})
     * @param inputEncoding the input file encoding (must not be {@literal null} or empty)
     * @param out the output file (must not be {@literal null})
     * @param outputEncoding the output file encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final File in, final String inputEncoding, final File out, final String outputEncoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("inputEncoding", inputEncoding);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("outputEncoding", outputEncoding);

        final Reader is = ReaderUtil.create(in, inputEncoding);
        try {
            assertNotSameFile(in, out);
            try (Writer os = WriterUtil.create(out, outputEncoding)) {
                return copyInternal(wrap(is), wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from File to StringBuilder
    //
    /**
     * Copies from a file to a {@link StringBuilder} using the default charset.
     *
     * @param in the file (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final File in, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(in);
        try {
            return copyInternal(wrap(is), out);
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a file to a {@link StringBuilder} using the specified encoding.
     *
     * @param in the file (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final File in, final String encoding, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(in, encoding);
        try {
            return copyInternal(wrap(is), out);
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from URL to OutputStream
    //
    /**
     * Copies from a URL to an output stream.
     * <p>
     * The output stream is not closed.
     * </p>
     *
     * @param in the URL (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final URL in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            if (out instanceof FileOutputStream) {
                return copyInternal(wrap(is), (FileOutputStream) out);
            }
            return copyInternal(wrap(is), wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from URL to Writer
    //
    /**
     * Copies from a URL to a writer using the default charset.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the URL (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final URL in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            return copyInternal(new InputStreamReader(wrap(is)), wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a URL to a writer using the specified encoding.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the URL (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final URL in, final String encoding, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            return copyInternal(ReaderUtil.create(wrap(is), encoding), wrap(out));
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from URL to File
    //
    /**
     * Copies from a URL to a file.
     *
     * @param in the URL (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @return the number of bytes copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final URL in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            assertNotSameFile(in, out);
            try (FileOutputStream os = OutputStreamUtil.create(out)) {
                return copyInternal(wrap(is), os);
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a URL with the specified encoding to a file with the default charset.
     *
     * @param in the URL (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the output file (must not be {@literal null})
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final URL in, final String encoding, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            assertNotSameFile(in, out);
            // Created first so that an unknown encoding is reported before the output file is truncated.
            final Reader reader = ReaderUtil.create(wrap(is), encoding);
            try (Writer os = WriterUtil.create(out)) {
                return copyInternal(reader, wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a URL with the default charset to a file with the specified encoding.
     *
     * @param in the URL (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final URL in, final File out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        final InputStream is = URLUtil.openStream(in);
        try {
            assertNotSameFile(in, out);
            try (Writer os = WriterUtil.create(out, encoding)) {
                return copyInternal(new InputStreamReader(wrap(is)), wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a URL with the specified encoding to a file with the specified encoding.
     *
     * @param in the URL (must not be {@literal null})
     * @param inputEncoding the URL encoding (must not be {@literal null} or empty)
     * @param out the file (must not be {@literal null})
     * @param outputEncoding the file encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     * @throws IORuntimeException if an I/O error occurs, or if the input and the output are the same file
     */
    public static long copy(final URL in, final String inputEncoding, final File out, final String outputEncoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("inputEncoding", inputEncoding);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("outputEncoding", outputEncoding);

        final InputStream is = URLUtil.openStream(in);
        try {
            assertNotSameFile(in, out);
            // Created first so that an unknown encoding is reported before the output file is truncated.
            final Reader reader = ReaderUtil.create(wrap(is), inputEncoding);
            try (Writer os = WriterUtil.create(out, outputEncoding)) {
                return copyInternal(reader, wrap(os));
            } catch (final IOException e) {
                throw new IORuntimeException(e);
            }
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from URL to StringBuilder
    //
    /**
     * Copies from a URL to a {@link StringBuilder} using the default charset.
     *
     * @param in the URL (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final URL in, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            return copyInternal(new InputStreamReader(wrap(is)), out);
        } finally {
            CloseableUtil.close(is);
        }
    }

    /**
     * Copies from a URL to a {@link StringBuilder} using the specified encoding.
     *
     * @param in the URL (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final URL in, final String encoding, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final InputStream is = URLUtil.openStream(in);
        try {
            return copyInternal(ReaderUtil.create(wrap(is), encoding), out);
        } finally {
            CloseableUtil.close(is);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from bytes to OutputStream
    //
    /**
     * Copies from a byte array to an output stream.
     * <p>
     * The output stream is not closed.
     * </p>
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final byte[] in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final ByteArrayInputStream is = new ByteArrayInputStream(in);
        if (out instanceof FileOutputStream) {
            return copyInternal(is, (FileOutputStream) out);
        }
        return copyInternal(is, wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from bytes to Writer
    //
    /**
     * Copies from a byte array to a writer using the default charset.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = new InputStreamReader(new ByteArrayInputStream(in));
        return copyInternal(is, wrap(out));
    }

    /**
     * Copies from a byte array to a writer using the specified encoding.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the byte array (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final String encoding, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(new ByteArrayInputStream(in), encoding);
        return copyInternal(is, wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from bytes to File
    //
    /**
     * Copies from a byte array to a file.
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @return the number of bytes copied
     */
    public static long copy(final byte[] in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (FileOutputStream os = OutputStreamUtil.create(out)) {
            // Unlike a single FileChannel.write, which may write only a part, this writes everything or fails.
            os.write(in);
            return in.length;
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies from a byte array with the specified encoding to a file with the default charset.
     *
     * @param in the byte array (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @param out the file (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final String encoding, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(new ByteArrayInputStream(in), encoding);
        try (Writer os = WriterUtil.create(out)) {
            return copyInternal(is, wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies from a byte array with the default charset to a file with the specified encoding.
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final File out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        final Reader is = new InputStreamReader(new ByteArrayInputStream(in));
        try (Writer os = WriterUtil.create(out, encoding)) {
            return copyInternal(is, wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies from a byte array with the specified encoding to a file with the specified encoding.
     *
     * @param in the byte array (must not be {@literal null})
     * @param inputEncoding the input encoding (must not be {@literal null} or empty)
     * @param out the file (must not be {@literal null})
     * @param outputEncoding the output encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final String inputEncoding, final File out, final String outputEncoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("inputEncoding", inputEncoding);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("outputEncoding", outputEncoding);

        final Reader is = ReaderUtil.create(new ByteArrayInputStream(in), inputEncoding);
        try (Writer os = WriterUtil.create(out, outputEncoding)) {
            return copyInternal(is, wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from bytes to StringBuilder
    //
    /**
     * Copies from a byte array to a {@link StringBuilder} using the default charset.
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        final Reader is = new InputStreamReader(new ByteArrayInputStream(in));
        return copyInternal(is, out);
    }

    /**
     * Copies from a byte array with the specified encoding to a {@link StringBuilder}.
     *
     * @param in the byte array (must not be {@literal null})
     * @param out the {@link StringBuilder} (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final byte[] in, final String encoding, final StringBuilder out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotEmpty("encoding", encoding);
        assertArgumentNotNull("out", out);

        final Reader is = ReaderUtil.create(new ByteArrayInputStream(in), encoding);
        return copyInternal(is, out);
    }

    // ////////////////////////////////////////////////////////////////
    // from String to OutputStream
    //
    /**
     * Copies a string to an output stream using the default charset.
     * <p>
     * The output stream is not closed.
     * </p>
     *
     * @param in the string (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final String in, final OutputStream out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (Writer os = new OutputStreamWriter(new NonClosingOutputStream(wrap(out)))) {
            return copyInternal(new StringReader(in), os);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies a string to an output stream using the specified encoding.
     * <p>
     * The output stream is not closed.
     * </p>
     *
     * @param in the string (must not be {@literal null})
     * @param out the output stream (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final String in, final OutputStream out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        try (Writer os = WriterUtil.create(new NonClosingOutputStream(wrap(out)), encoding)) {
            return copyInternal(new StringReader(in), os);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // from String to Writer
    //
    /**
     * Copies a string to a writer.
     * <p>
     * The writer is not closed.
     * </p>
     *
     * @param in the string (must not be {@literal null})
     * @param out the writer (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final String in, final Writer out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        return copyInternal(new StringReader(in), wrap(out));
    }

    // ////////////////////////////////////////////////////////////////
    // from String to File
    //
    /**
     * Copies a string to a file using the default charset.
     *
     * @param in the string (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @return the number of characters copied
     */
    public static long copy(final String in, final File out) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);

        try (Writer os = WriterUtil.create(out)) {
            return copyInternal(new StringReader(in), wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies a string to a file using the specified encoding.
     *
     * @param in the string (must not be {@literal null})
     * @param out the file (must not be {@literal null})
     * @param encoding the encoding (must not be {@literal null} or empty)
     * @return the number of characters copied
     */
    public static long copy(final String in, final File out, final String encoding) {
        assertArgumentNotNull("in", in);
        assertArgumentNotNull("out", out);
        assertArgumentNotEmpty("encoding", encoding);

        try (Writer os = WriterUtil.create(out, encoding)) {
            return copyInternal(new StringReader(in), wrap(os));
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    // ////////////////////////////////////////////////////////////////
    // internal methods
    //
    /**
     * Copies the contents of an input stream to an output stream.
     * <p>
     * Neither the input stream nor the output stream is closed.
     * </p>
     *
     * @param in the input stream
     * @param out the output stream
     * @return the number of bytes copied
     */
    protected static long copyInternal(final InputStream in, final OutputStream out) {
        try {
            final byte[] buf = new byte[DEFAULT_BUF_SIZE];
            int len;
            long amount = 0;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                amount += len;
            }
            out.flush();
            return amount;
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies the contents of a file input stream to an output stream.
     * <p>
     * Neither the file input stream nor the output stream is closed.
     * </p>
     *
     * @param in the file input stream
     * @param out the output stream
     * @return the number of bytes copied
     */
    protected static long copyInternal(final FileInputStream in, final OutputStream out) {
        // Read through the stream, not its channel: it starts at the current position and also works for a pipe.
        return copyInternal((InputStream) in, out);
    }

    /**
     * Copies the contents of an input stream to a file output stream.
     * <p>
     * Neither the input stream nor the file output stream is closed.
     * </p>
     *
     * @param in the input stream
     * @param out the file output stream
     * @return the number of bytes copied
     */
    protected static long copyInternal(final InputStream in, final FileOutputStream out) {
        // Write at the stream's current position so that content already written to it is kept.
        return copyInternal(in, (OutputStream) out);
    }

    /**
     * Copies the contents of a file input stream to a file output stream.
     * <p>
     * Neither the file input stream nor the file output stream is closed.
     * </p>
     *
     * @param in the file input stream
     * @param out the file output stream
     * @return the number of bytes copied
     */
    protected static long copyInternal(final FileInputStream in, final FileOutputStream out) {
        final FileChannel ic = in.getChannel();
        final long size = ChannelUtil.size(ic);
        final long start = size > 0 ? positionOf(ic) : -1L;
        if (start < 0) {
            // A pipe, or a file which reports no size such as those under /proc.
            return copyInternal((InputStream) in, (OutputStream) out);
        }
        try {
            final FileChannel oc = out.getChannel();
            long position = start;
            while (position < size) {
                final long transferred = ic.transferTo(position, size - position, oc);
                if (transferred <= 0) {
                    break;
                }
                position += transferred;
            }
            // transferTo does not move the source, so leave the stream where the copy ended.
            ic.position(position);
            if (position < size) {
                return position - start + copyInternal((InputStream) in, (OutputStream) out);
            }
            return position - start;
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Returns the position of the channel, or -1 if the channel is not seekable.
     */
    private static long positionOf(final FileChannel channel) {
        try {
            return channel.position();
        } catch (final IOException e) {
            return -1L; // "Illegal seek"
        }
    }

    private static void assertNotSameFile(final URL in, final File out) {
        if ("file".equals(in.getProtocol())) {
            assertNotSameFile(URLUtil.toFile(in), out);
        }
    }

    /** Opening the output truncates it, which would destroy the input if both are the same file. */
    private static void assertNotSameFile(final File in, final File out) {
        try {
            if (in.exists() && out.exists() && Files.isSameFile(in.toPath(), out.toPath())) {
                throw new IORuntimeException(new IOException("Input and output are the same file: " + in));
            }
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies the contents of a reader to a writer.
     * <p>
     * Neither the reader nor the writer is closed.
     * </p>
     *
     * @param in the reader
     * @param out the writer
     * @return the number of characters copied
     */
    protected static long copyInternal(final Reader in, final Writer out) {
        try {
            final char[] buf = new char[DEFAULT_BUF_SIZE];
            int len;
            long amount = 0;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
                amount += len;
            }
            out.flush();
            return amount;
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Copies the contents of a reader to a {@link StringBuilder}.
     *
     * @param in the reader
     * @param out the {@link StringBuilder}
     * @return the number of characters copied
     */
    protected static long copyInternal(final Reader in, final StringBuilder out) {
        try {
            final char[] buf = new char[DEFAULT_BUF_SIZE];
            int len;
            long amount = 0;
            while ((len = in.read(buf)) != -1) {
                out.append(buf, 0, len);
                amount += len;
            }
            return amount;
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Wraps the input stream with a {@link BufferedInputStream} if necessary.
     *
     * @param is the input stream
     * @return the wrapped input stream
     */
    protected static InputStream wrap(final InputStream is) {
        if (is instanceof BufferedInputStream) {
            return is;
        }
        if (is instanceof ByteArrayInputStream) {
            return is;
        }
        return new BufferedInputStream(is, DEFAULT_BUF_SIZE);
    }

    /**
     * Wraps the output stream with a {@link BufferedOutputStream} if necessary.
     *
     * @param os the output stream
     * @return the wrapped output stream
     */
    protected static OutputStream wrap(final OutputStream os) {
        if (os instanceof BufferedOutputStream) {
            return os;
        }
        if (os instanceof ByteArrayOutputStream) {
            return os;
        }
        return new BufferedOutputStream(os, DEFAULT_BUF_SIZE);
    }

    /**
     * Wraps the reader with a {@link BufferedReader} if necessary.
     *
     * @param reader the reader
     * @return the wrapped reader
     */
    protected static Reader wrap(final Reader reader) {
        if (reader instanceof BufferedReader) {
            return reader;
        }
        if (reader instanceof StringReader) {
            return reader;
        }
        return new BufferedReader(reader, DEFAULT_BUF_SIZE);
    }

    /**
     * Wraps the writer with a {@link BufferedWriter} if necessary.
     *
     * @param writer the writer
     * @return the wrapped writer
     */
    protected static Writer wrap(final Writer writer) {
        if (writer instanceof BufferedWriter) {
            return writer;
        }
        if (writer instanceof StringWriter) {
            return writer;
        }
        return new BufferedWriter(writer, DEFAULT_BUF_SIZE);
    }

    /** Lets a writer be closed, to finish its encoder, while the underlying stream stays open. */
    private static final class NonClosingOutputStream extends FilterOutputStream {

        NonClosingOutputStream(final OutputStream out) {
            super(out);
        }

        @Override
        public void write(final byte[] b, final int off, final int len) throws IOException {
            out.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            out.flush();
        }
    }

}
