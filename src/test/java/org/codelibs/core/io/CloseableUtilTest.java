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
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.OutputStream;

import org.codelibs.core.exception.IORuntimeException;
import org.junit.Test;

/**
 * @author shot
 */
public class CloseableUtilTest {

    /**
     * @throws Exception
     */
    @Test
    public void testClose() throws Exception {
        final NotifyOutputStream out = new NotifyOutputStream();
        CloseableUtil.close(out);
        assertThat(out.getNotify(), is("closed"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCloseNull() throws Exception {
        CloseableUtil.close((OutputStream) null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testClose_noThrowIOException() throws Exception {
        final OutputStream out = new IOExceptionOccurOutputStream();
        CloseableUtil.close(out);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCloseAndRethrow() throws Exception {
        final NotifyOutputStream out = new NotifyOutputStream();
        CloseableUtil.closeAndRethrow(out);
        assertThat(out.getNotify(), is("closed"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCloseAndRethrowNull() throws Exception {
        CloseableUtil.closeAndRethrow((OutputStream) null);
    }

    /**
     * @throws Exception
     */
    @Test(expected = IORuntimeException.class)
    public void testCloseAndRethrow_propagatesIOException() throws Exception {
        CloseableUtil.closeAndRethrow(new IOExceptionOccurOutputStream());
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCloseQuietly() throws Exception {
        final NotifyOutputStream out = new NotifyOutputStream();
        CloseableUtil.closeQuietly(out);
        assertThat(out.getNotify(), is("closed"));
        CloseableUtil.closeQuietly(new IOExceptionOccurOutputStream());
        CloseableUtil.closeQuietly((OutputStream) null);
    }

    private static class NotifyOutputStream extends OutputStream {
        private String notify_;

        @Override
        public void write(final int arg0) throws IOException {
        }

        @Override
        public void close() throws IOException {
            super.close();
            notify_ = "closed";
        }

        public String getNotify() {
            return notify_;
        }
    }

    private static class IOExceptionOccurOutputStream extends OutputStream {

        @Override
        public void write(final int arg0) throws IOException {
        }

        @Override
        public void close() throws IOException {
            throw new IOException();
        }

    }
}
