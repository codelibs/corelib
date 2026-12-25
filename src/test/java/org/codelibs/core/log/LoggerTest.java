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
package org.codelibs.core.log;

import static org.codelibs.core.log.Logger.format;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import org.codelibs.core.exception.ClIllegalArgumentException;
import org.codelibs.core.misc.DisposableUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * The test class path has no SLF4J provider, so {@link Logger} writes to java.util.logging.
 *
 * @author higa
 *
 */
public class LoggerTest {

    private final Logger logger = Logger.getLogger(getClass());

    private final java.util.logging.Logger julLogger = java.util.logging.Logger.getLogger(LoggerTest.class.getName());

    private final List<LogRecord> records = new ArrayList<>();

    private final Handler handler = new Handler() {
        @Override
        public void publish(final LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };

    /**
     * @throws Exception
     */
    @Before
    public void setUp() throws Exception {
        julLogger.addHandler(handler);
        julLogger.setUseParentHandlers(false);
        julLogger.setLevel(Level.INFO);
    }

    /**
     * @throws Exception
     */
    @After
    public void tearDown() throws Exception {
        julLogger.removeHandler(handler);
        julLogger.setUseParentHandlers(true);
        julLogger.setLevel(null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetLogger() throws Exception {
        assertThat(Logger.getLogger(getClass()), is(sameInstance(Logger.getLogger(getClass()))));
    }

    /**
     * The thread that initializes the Logger must not keep the Logger lock while it waits for the DisposableUtil lock.
     *
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testGetLoggerWhileDisposableUtilIsLocked() throws Exception {
        DisposableUtil.dispose();
        final Thread initializer = new Thread(() -> Logger.getLogger(String.class));
        initializer.setDaemon(true);
        final Thread holder = new Thread(() -> {
            synchronized (DisposableUtil.class) {
                initializer.start();
                while (initializer.getState() != Thread.State.BLOCKED && initializer.getState() != Thread.State.TERMINATED) {
                    Thread.onSpinWait();
                }
                Logger.getLogger(Integer.class);
            }
        });
        holder.setDaemon(true);
        holder.start();

        holder.join(5000);
        assertThat(holder.isAlive(), is(false));
        initializer.join(5000);
        assertThat(initializer.isAlive(), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testDebug() throws Exception {
        logger.debug("disabled");
        assertThat(records.size(), is(0));

        julLogger.setLevel(Level.FINE);
        final Exception e = new Exception();
        logger.debug("debug");
        logger.debug("debug with exception", e);

        assertThat(records.size(), is(2));
        assertRecord(0, Level.FINE, "debug", null);
        assertRecord(1, Level.FINE, "debug with exception", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testInfo() throws Exception {
        final Exception e = new Exception();
        logger.info("info");
        logger.info("info with exception", e);

        assertThat(records.size(), is(2));
        assertRecord(0, Level.INFO, "info", null);
        assertRecord(1, Level.INFO, "info with exception", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testWarn() throws Exception {
        final Exception e = new Exception();
        logger.warn("warn");
        logger.warn("warn with exception", e);

        assertThat(records.size(), is(2));
        assertRecord(0, Level.WARNING, "warn", null);
        assertRecord(1, Level.WARNING, "warn with exception", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testError() throws Exception {
        final Exception e = new Exception();
        logger.error("error");
        logger.error("error with exception", e);

        assertThat(records.size(), is(2));
        assertRecord(0, Level.SEVERE, "error", null);
        assertRecord(1, Level.SEVERE, "error with exception", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testFatal() throws Exception {
        final Exception e = new Exception();
        logger.fatal("fatal");
        logger.fatal("fatal with exception", e);

        assertThat(records.size(), is(2));
        assertRecord(0, Level.SEVERE, "fatal", null);
        assertRecord(1, Level.SEVERE, "fatal with exception", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLog() throws Exception {
        logger.log("ILOGTEST0001");

        assertRecord(0, Level.INFO, "test", null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLogWithArgs() throws Exception {
        logger.log("ILOGTEST0002", "x", "y");

        assertRecord(0, Level.INFO, "test x y", null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLogWithException() throws Exception {
        final Exception e = new Exception();
        logger.log(format("ILOGTEST0001"), e);

        assertRecord(0, Level.INFO, "test", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLogWithArgsAndException() throws Exception {
        final Exception e = new Exception();
        logger.log(format("ILOGTEST0002", "1", "2"), e);

        assertRecord(0, Level.INFO, "test 1 2", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testLogThrowable() throws Exception {
        final Exception e = new Exception("boom");
        logger.log(e);

        assertRecord(0, Level.SEVERE, "boom", e);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testDisabledMessageIsNotBuilt() throws Exception {
        final int[] count = new int[1];
        final Object arg = new Object() {
            @Override
            public String toString() {
                count[0]++;
                return "arg";
            }
        };

        logger.log("DLOGTEST0001", arg);

        assertThat(count[0], is(0));
        assertThat(records.size(), is(0));
    }

    /**
     * Test method for
     * {@link org.codelibs.core.log.Logger#format(String, Object...)} .
     */
    @Test
    public void testFormat() {
        final ClIllegalArgumentException e = assertThrows(ClIllegalArgumentException.class, () -> Logger.format("AUTL0009", "hoge"));
        assertThat(e.getMessage(), is("[ECL0009]argument[messageCode] is illegal. because messageCode : AUTL0009."));
    }

    private void assertRecord(final int index, final Level level, final String message, final Throwable thrown) {
        final LogRecord record = records.get(index);
        assertThat(record.getLevel(), is(level));
        assertThat(record.getMessage(), is(message));
        if (thrown == null) {
            assertThat(record.getThrown(), is(nullValue()));
        } else {
            assertThat(record.getThrown(), is(sameInstance(thrown)));
        }
    }

}
